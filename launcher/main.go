// 구룡강호 런처. 창은 브라우저의 앱 모드로 띄우고, 로그인과 게임 실행은 공식 마인크래프트 런처에 맡긴다.
package main

import (
	"crypto/rand"
	"embed"
	"encoding/hex"
	"encoding/json"
	"fmt"
	"io/fs"
	"net"
	"net/http"
	"os"
	"strings"
	"sync/atomic"
	"time"
)

//go:embed web
var webFS embed.FS

//go:embed all:payload
var payload embed.FS

type config struct {
	Server string `json:"server"`
	Memory int    `json:"memory"`
	Feed   string `json:"feed"` // 새 판을 알려 주는 주소. 비어 있으면 묻지 않는다.
}

func (a *app) loadConfig() config {
	c := config{Memory: 4}
	if b, err := payload.ReadFile("payload/launcher.json"); err == nil {
		_ = json.Unmarshal(b, &c)
	}
	if b, err := os.ReadFile(a.path("launcher.json")); err == nil {
		_ = json.Unmarshal(b, &c)
	}
	if c.Memory < 2 || c.Memory > 16 {
		c.Memory = 4
	}
	return c
}

type app struct {
	home, mc string
	seen     atomic.Int64
}

func reply(w http.ResponseWriter, v any, err error) {
	w.Header().Set("Content-Type", "application/json; charset=utf-8")
	if err != nil {
		w.WriteHeader(http.StatusBadRequest)
		v = map[string]string{"error": err.Error()}
	}
	_ = json.NewEncoder(w).Encode(v)
}

// handler는 이 컴퓨터에서 연 창만 쓸 수 있도록 주소와 열쇠를 함께 확인한다.
func (a *app) handler(host, key string) http.Handler {
	mux := http.NewServeMux()
	web, _ := fs.Sub(webFS, "web")
	mux.Handle("/", http.FileServerFS(web))
	api := func(path string, f func(r *http.Request) (any, error)) {
		mux.HandleFunc("POST /api/"+path, func(w http.ResponseWriter, r *http.Request) {
			if r.Header.Get("X-Key") != key {
				reply(w, nil, fmt.Errorf("이 창에서는 쓸 수 없습니다"))
				return
			}
			a.seen.Store(time.Now().Unix())
			v, err := f(r)
			reply(w, v, err)
		})
	}
	api("state", func(*http.Request) (any, error) { return a.state(), nil })
	api("beat", func(*http.Request) (any, error) { return true, nil })
	api("ping", func(*http.Request) (any, error) { return ping(a.loadConfig().Server) })
	api("save", func(r *http.Request) (any, error) {
		c := a.loadConfig()
		if err := json.NewDecoder(http.MaxBytesReader(nil, r.Body, 4096)).Decode(&c); err != nil {
			return nil, fmt.Errorf("설정을 읽지 못했습니다")
		}
		c.Server = strings.TrimSpace(c.Server)
		if c.Server != "" {
			if _, _, err := splitAddr(c.Server); err != nil {
				return nil, err
			}
		}
		c.Memory = min(16, max(2, c.Memory))
		return c, a.saveConfig(c)
	})
	api("play", func(*http.Request) (any, error) { return a.play() })
	return http.HandlerFunc(func(w http.ResponseWriter, r *http.Request) {
		if r.Host != host {
			http.Error(w, "", http.StatusForbidden)
			return
		}
		w.Header().Set("Content-Security-Policy", "default-src 'self'; frame-ancestors 'none'")
		w.Header().Set("Cache-Control", "no-store")
		mux.ServeHTTP(w, r)
	})
}

func main() {
	a := &app{home: homeDir(), mc: minecraftDir()}
	if len(os.Args) > 1 && os.Args[1] == "--install" { // 창 없이 설치만
		if err := a.install(); err != nil {
			fmt.Fprintln(os.Stderr, err)
			os.Exit(1)
		}
		fmt.Println("설치했습니다:", a.home)
		return
	}
	l, err := net.Listen("tcp", "127.0.0.1:0")
	if err != nil {
		alert("런처를 열지 못했습니다: " + err.Error())
		return
	}
	b := make([]byte, 16)
	_, _ = rand.Read(b)
	key, host := hex.EncodeToString(b), l.Addr().String()
	a.seen.Store(time.Now().Add(time.Minute).Unix())
	go func() { _ = http.Serve(l, a.handler(host, key)) }()
	url := "http://" + host + "/#" + key
	if len(os.Args) > 1 && os.Args[1] == "--serve" {
		fmt.Println(url)
	} else if err := openWindow(url, a.path("window")); err != nil {
		alert("창을 띄우지 못했습니다: " + err.Error())
		return
	}
	for time.Now().Unix()-a.seen.Load() < 20 { // 창이 닫히면 따라 끝난다
		time.Sleep(time.Second)
	}
}
