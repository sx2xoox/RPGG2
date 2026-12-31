package main

import (
	"bytes"
	"crypto/sha256"
	"encoding/base64"
	"encoding/binary"
	"encoding/hex"
	"encoding/json"
	"errors"
	"fmt"
	"io"
	"net/http"
	"net/url"
	"os"
	"path/filepath"
	"regexp"
	"strings"
	"time"
)

const (
	gameVersion = "26.4"
	profileKey  = "guryong-gangho"
)

func (a *app) path(p ...string) string { return filepath.Join(append([]string{a.home}, p...)...) }

func writeFile(path string, b []byte) error {
	if old, err := os.ReadFile(path); err == nil && bytes.Equal(old, b) {
		return nil
	}
	if err := os.MkdirAll(filepath.Dir(path), 0o755); err != nil {
		return err
	}
	tmp := path + ".new"
	if err := os.WriteFile(tmp, b, 0o644); err != nil {
		return err
	}
	return os.Rename(tmp, path)
}

func (a *app) saveConfig(c config) error {
	b, _ := json.MarshalIndent(c, "", "  ")
	return writeFile(a.path("launcher.json"), b)
}

type state struct {
	Config    config `json:"config"`
	Version   string `json:"version"`
	Installed bool   `json:"installed"`
	Minecraft bool   `json:"minecraft"`
	Home      string `json:"home"`
}

func (a *app) state() state {
	_, err := os.Stat(a.mc)
	return state{a.loadConfig(), modVersion(), a.installed(), err == nil, a.home}
}

func loaderProfile() (id string, b []byte, err error) {
	b, err = payload.ReadFile("payload/fabric.json")
	if err != nil {
		return "", nil, errors.New("런처 안에 게임 파일이 없습니다. tools/pack.sh로 묶은 런처를 쓰세요")
	}
	var v struct {
		ID string `json:"id"`
	}
	err = json.Unmarshal(b, &v)
	return v.ID, b, err
}

func mods() (names []string) {
	es, _ := payload.ReadDir("payload")
	for _, e := range es {
		if strings.HasSuffix(e.Name(), ".jar") {
			names = append(names, e.Name())
		}
	}
	return
}

func modVersion() string {
	for _, n := range mods() {
		if v, ok := strings.CutPrefix(n, "guryong-"); ok {
			return strings.TrimSuffix(v, ".jar")
		}
	}
	return ""
}

func (a *app) installed() bool {
	names := mods()
	for _, n := range names {
		if _, err := os.Stat(a.path("mods", n)); err != nil {
			return false
		}
	}
	return len(names) > 0
}

// install은 구룡강호 전용 폴더만 채운다. 원래 쓰던 마인크래프트 설정과 세이브는 건드리지 않는다.
func (a *app) install() error {
	if _, err := os.Stat(a.mc); err != nil {
		return errors.New("마인크래프트가 설치되어 있지 않습니다. 공식 런처를 먼저 한 번 실행해 주세요")
	}
	c := a.loadConfig()
	id, loader, err := loaderProfile()
	if err != nil {
		return err
	}
	if err := writeFile(filepath.Join(a.mc, "versions", id, id+".json"), loader); err != nil {
		return fmt.Errorf("게임 판을 적지 못했습니다: %w", err)
	}
	keep := map[string]bool{}
	for _, n := range mods() {
		keep[n] = true
		b, err := payload.ReadFile("payload/" + n)
		if err != nil {
			return err
		}
		if err := writeFile(a.path("mods", n), b); err != nil {
			return fmt.Errorf("모드를 옮기지 못했습니다. 게임이 켜져 있다면 끄고 다시 눌러 주세요: %w", err)
		}
	}
	for _, pat := range []string{"guryong-*.jar", "fabric-api-*.jar"} { // 지난 판만 치운다
		old, _ := filepath.Glob(a.path("mods", pat))
		for _, f := range old {
			if !keep[filepath.Base(f)] {
				_ = os.Remove(f)
			}
		}
	}
	if err := a.update(c.Feed); err != nil {
		return err
	}
	if _, err := os.Stat(a.path("options.txt")); err != nil {
		if err := writeFile(a.path("options.txt"), []byte("lang:ko_kr\ntutorialStep:none\nskipMultiplayerWarning:true\njoinedFirstServer:true\nonboardAccessibility:false\n")); err != nil {
			return err
		}
	}
	if err := writeFile(a.path("config", "guryong_server.txt"), []byte(c.Server)); err != nil {
		return err
	}
	if c.Server != "" {
		if err := writeFile(a.path("servers.dat"), serversDat("구룡강호", c.Server)); err != nil {
			return err
		}
	}
	return a.profile(id, c)
}

// profile은 공식 런처의 목록에 '구룡강호' 칸을 하나 더한다. 다른 칸은 읽은 그대로 돌려놓는다.
func (a *app) profile(version string, c config) error {
	files := []string{"launcher_profiles.json", "launcher_profiles_microsoft_store.json"}
	done := false
	for i, f := range files {
		p := filepath.Join(a.mc, f)
		b, err := os.ReadFile(p)
		if err != nil {
			if i == 0 || done {
				continue
			}
			p, b = filepath.Join(a.mc, files[0]), []byte(`{"profiles":{},"settings":{},"version":3}`)
		}
		root := map[string]json.RawMessage{}
		if err := json.Unmarshal(b, &root); err != nil {
			return errors.New("공식 런처의 목록 파일이 깨져 있어 손대지 않았습니다: " + p)
		}
		list := map[string]json.RawMessage{}
		if r, ok := root["profiles"]; ok {
			if err := json.Unmarshal(r, &list); err != nil {
				return errors.New("공식 런처의 목록 파일이 깨져 있어 손대지 않았습니다: " + p)
			}
		}
		now := time.Now().UTC().Format("2006-01-02T15:04:05.000Z")
		mine := map[string]any{"created": now, "icon": "Grass"}
		if old, ok := list[profileKey]; ok {
			_ = json.Unmarshal(old, &mine)
		}
		if ic, err := webFS.ReadFile("web/seal.png"); err == nil {
			mine["icon"] = "data:image/png;base64," + base64.StdEncoding.EncodeToString(ic)
		}
		mine["name"], mine["type"], mine["lastUsed"], mine["lastVersionId"], mine["gameDir"] = "구룡강호", "custom", now, version, a.home
		mine["javaArgs"] = fmt.Sprintf("-Xmx%dG -XX:+UseZGC", c.Memory)
		list[profileKey], _ = json.Marshal(mine)
		root["profiles"], _ = json.Marshal(list)
		out, err := json.MarshalIndent(root, "", "  ")
		if err != nil {
			return err
		}
		if _, err := os.Stat(p + ".guryong-backup"); err != nil && len(b) > 60 {
			_ = os.WriteFile(p+".guryong-backup", b, 0o600)
		}
		if err := writeFile(p, out); err != nil {
			return fmt.Errorf("공식 런처 목록에 적지 못했습니다: %w", err)
		}
		done = true
	}
	return nil
}

func (a *app) play() (any, error) {
	if err := a.install(); err != nil {
		return nil, err
	}
	if err := openMinecraft(); err != nil {
		return nil, errors.New("설치는 끝났습니다. 공식 런처를 찾지 못했으니 직접 열고 '구룡강호'를 골라 주세요")
	}
	return map[string]bool{"running": launcherRunning()}, nil
}

// update는 feed에 적힌 목록과 비교해 새 판을 받는다. 지문이 다르면 버린다.
func (a *app) update(feed string) error {
	if feed == "" {
		return nil
	}
	u, err := url.Parse(feed)
	if err != nil || u.Scheme != "https" {
		return errors.New("새 판 주소는 https여야 합니다")
	}
	var m struct {
		Files []struct{ Name, URL, SHA256 string } `json:"files"`
	}
	b, err := fetch(feed, 1<<20)
	if err != nil {
		return nil // 받을 곳이 잠시 안 되면 지금 판으로 들어간다
	}
	if err := json.Unmarshal(b, &m); err != nil {
		return nil
	}
	name := regexp.MustCompile(`^(guryong|fabric-api)-[0-9A-Za-z.+_-]+\.jar$`)
	for _, f := range m.Files {
		if !name.MatchString(f.Name) || !strings.HasPrefix(f.URL, "https://") {
			return errors.New("새 판 목록에 이상한 파일이 있어 받지 않았습니다: " + f.Name)
		}
		if sum(a.path("mods", f.Name)) == strings.ToLower(f.SHA256) {
			continue
		}
		b, err := fetch(f.URL, 200<<20)
		if err != nil {
			return fmt.Errorf("새 판을 받다가 끊겼습니다: %w", err)
		}
		h := sha256.Sum256(b)
		if hex.EncodeToString(h[:]) != strings.ToLower(f.SHA256) {
			return errors.New("받은 파일이 목록과 달라 버렸습니다: " + f.Name)
		}
		if err := writeFile(a.path("mods", f.Name), b); err != nil {
			return err
		}
		pre := strings.SplitAfter(f.Name, "-")[0]
		if strings.HasPrefix(f.Name, "fabric-api-") {
			pre = "fabric-api-"
		}
		old, _ := filepath.Glob(a.path("mods", pre+"*.jar"))
		for _, o := range old {
			if filepath.Base(o) != f.Name {
				_ = os.Remove(o)
			}
		}
	}
	return nil
}

func sum(p string) string {
	b, err := os.ReadFile(p)
	if err != nil {
		return ""
	}
	h := sha256.Sum256(b)
	return hex.EncodeToString(h[:])
}

func fetch(u string, limit int64) ([]byte, error) {
	r, err := (&http.Client{Timeout: 5 * time.Minute}).Get(u)
	if err != nil {
		return nil, err
	}
	defer r.Body.Close()
	if r.StatusCode != http.StatusOK {
		return nil, errors.New(r.Status)
	}
	b, err := io.ReadAll(io.LimitReader(r.Body, limit+1))
	if err == nil && int64(len(b)) > limit {
		err = errors.New("파일이 너무 큽니다")
	}
	return b, err
}

// serversDat은 여럿이 하기 목록에 우리 서버 하나를 적는다.
func serversDat(name, ip string) []byte {
	var b bytes.Buffer
	str := func(s string) {
		_ = binary.Write(&b, binary.BigEndian, uint16(len(s)))
		b.WriteString(s)
	}
	b.WriteByte(10)
	str("")
	b.WriteByte(9)
	str("servers")
	b.WriteByte(10)
	_ = binary.Write(&b, binary.BigEndian, int32(1))
	for _, kv := range [][2]string{{"name", name}, {"ip", ip}} {
		b.WriteByte(8)
		str(kv[0])
		str(kv[1])
	}
	b.WriteByte(0)
	b.WriteByte(0)
	return b.Bytes()
}
