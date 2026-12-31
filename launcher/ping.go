package main

import (
	"bufio"
	"bytes"
	"encoding/binary"
	"encoding/json"
	"errors"
	"io"
	"net"
	"regexp"
	"strconv"
	"time"
)

var hostRe = regexp.MustCompile(`^[0-9A-Za-z가-힣]([0-9A-Za-z가-힣.-]{0,250}[0-9A-Za-z가-힣])?$`)

func splitAddr(s string) (string, int, error) {
	bad := errors.New("서버 주소가 이상합니다. 예: play.example.com 또는 192.168.0.5:25565")
	host, port := s, 25565
	if h, p, err := net.SplitHostPort(s); err == nil {
		n, err := strconv.Atoi(p)
		if err != nil || n < 1 || n > 65535 {
			return "", 0, bad
		}
		host, port = h, n
	}
	if net.ParseIP(host) == nil && !hostRe.MatchString(host) {
		return "", 0, bad
	}
	return host, port, nil
}

func varint(b *bytes.Buffer, v int) {
	u := uint32(v)
	for u >= 0x80 {
		b.WriteByte(byte(u) | 0x80)
		u >>= 7
	}
	b.WriteByte(byte(u))
}

func readVarint(r io.ByteReader) (int, error) {
	var v uint32
	for i := 0; i < 5; i++ {
		c, err := r.ReadByte()
		if err != nil {
			return 0, err
		}
		v |= uint32(c&0x7f) << (7 * i)
		if c < 0x80 {
			return int(int32(v)), nil
		}
	}
	return 0, errors.New("varint")
}

type pong struct {
	Set    bool `json:"set"`
	Open   bool `json:"open"`
	Online int  `json:"online"`
	Max    int  `json:"max"`
}

// ping은 서버에 몇 명이 있는지 묻는다.
func ping(addr string) (pong, error) {
	if addr == "" {
		return pong{}, nil
	}
	host, port, err := splitAddr(addr)
	if err != nil {
		return pong{}, err
	}
	p := pong{Set: true}
	c, err := net.DialTimeout("tcp", net.JoinHostPort(host, strconv.Itoa(port)), 3*time.Second)
	if err != nil {
		return p, nil
	}
	defer c.Close()
	_ = c.SetDeadline(time.Now().Add(4 * time.Second))
	var hello, out bytes.Buffer
	hello.WriteByte(0)
	varint(&hello, -1)
	varint(&hello, len(host))
	hello.WriteString(host)
	_ = binary.Write(&hello, binary.BigEndian, uint16(port))
	varint(&hello, 1)
	varint(&out, hello.Len())
	out.Write(hello.Bytes())
	out.Write([]byte{1, 0})
	if _, err := c.Write(out.Bytes()); err != nil {
		return p, nil
	}
	r := bufio.NewReader(c)
	for range 2 { // 묶음 길이, 묶음 번호
		if _, err := readVarint(r); err != nil {
			return p, nil
		}
	}
	n, err := readVarint(r)
	if err != nil || n <= 0 || n > 1<<20 {
		return p, nil
	}
	b := make([]byte, n)
	if _, err := io.ReadFull(r, b); err != nil {
		return p, nil
	}
	var v struct {
		Players struct{ Online, Max int }
	}
	if json.Unmarshal(b, &v) != nil {
		return p, nil
	}
	p.Open, p.Online, p.Max = true, v.Players.Online, v.Players.Max
	return p, nil
}
