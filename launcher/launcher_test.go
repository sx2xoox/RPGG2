package main

import (
	"encoding/json"
	"net/http"
	"net/http/httptest"
	"os"
	"path/filepath"
	"strings"
	"testing"
)

func tmp(t *testing.T) *app {
	a := &app{home: filepath.Join(t.TempDir(), "강호"), mc: filepath.Join(t.TempDir(), ".minecraft")}
	if err := os.MkdirAll(a.mc, 0o755); err != nil {
		t.Fatal(err)
	}
	return a
}

func TestInstallKeepsOtherProfiles(t *testing.T) {
	a := tmp(t)
	p := filepath.Join(a.mc, "launcher_profiles.json")
	if err := os.WriteFile(p, []byte(`{"profiles":{"x":{"name":"내 것","javaArgs":"-Xmx9G"}},"settings":{"keep":true},"version":3,"extra":[1]}`), 0o644); err != nil {
		t.Fatal(err)
	}
	if err := a.saveConfig(config{Server: "play.example.com", Memory: 6}); err != nil {
		t.Fatal(err)
	}
	if len(mods()) == 0 {
		t.Skip("묶이지 않은 런처")
	}
	if err := os.MkdirAll(a.path("mods"), 0o755); err != nil {
		t.Fatal(err)
	}
	for _, n := range []string{"guryong-0.0.1.jar", "other.jar"} {
		if err := os.WriteFile(a.path("mods", n), []byte("x"), 0o644); err != nil {
			t.Fatal(err)
		}
	}
	for range 2 {
		if err := a.install(); err != nil {
			t.Fatal(err)
		}
	}
	b, _ := os.ReadFile(p)
	var v struct {
		Profiles map[string]map[string]any
		Settings map[string]bool
		Extra    []int
	}
	if err := json.Unmarshal(b, &v); err != nil {
		t.Fatal(err)
	}
	me := v.Profiles[profileKey]
	if v.Profiles["x"]["name"] != "내 것" || !v.Settings["keep"] || len(v.Extra) != 1 {
		t.Fatalf("남의 설정이 바뀌었다: %s", b)
	}
	id := me["lastVersionId"].(string)
	if me["gameDir"] != a.home || !strings.Contains(me["javaArgs"].(string), "-Xmx6G") || !strings.HasSuffix(id, gameVersion) {
		t.Fatalf("칸이 이상하다: %v", me)
	}
	if _, err := os.Stat(filepath.Join(a.mc, "versions", id, id+".json")); err != nil {
		t.Fatal(err)
	}
	if _, err := os.Stat(a.path("mods", "guryong-0.0.1.jar")); err == nil {
		t.Fatal("지난 판이 남았다")
	}
	if _, err := os.Stat(a.path("mods", "other.jar")); err != nil {
		t.Fatal("남이 넣은 모드를 지웠다")
	}
	if !a.installed() {
		t.Fatal("설치되지 않았다")
	}
}

func TestBrokenProfileUntouched(t *testing.T) {
	a := tmp(t)
	p := filepath.Join(a.mc, "launcher_profiles.json")
	_ = os.WriteFile(p, []byte("{깨짐"), 0o644)
	if a.profile("v", config{Memory: 4}) == nil {
		t.Fatal("깨진 파일을 덮어썼다")
	}
	if b, _ := os.ReadFile(p); string(b) != "{깨짐" {
		t.Fatal("깨진 파일이 바뀌었다")
	}
}

func TestAddress(t *testing.T) {
	for s, ok := range map[string]bool{"play.example.com": true, "192.168.0.5:25566": true, "강호.한국": true, "a b": false, "x:99999": false, "http://x": false, "[::1]:25565": true, "-x": false} {
		if _, _, err := splitAddr(s); (err == nil) != ok {
			t.Errorf("%q %v", s, err)
		}
	}
}

func TestOnlyOurWindow(t *testing.T) {
	a := tmp(t)
	h := a.handler("127.0.0.1:1", "k")
	for _, c := range []struct {
		host, key string
		code      int
	}{{"127.0.0.1:1", "k", 200}, {"127.0.0.1:1", "", 400}, {"evil.example", "k", 403}} {
		r := httptest.NewRequest(http.MethodPost, "/api/state", nil)
		r.Host = c.host
		r.Header.Set("X-Key", c.key)
		w := httptest.NewRecorder()
		h.ServeHTTP(w, r)
		if w.Code != c.code {
			t.Errorf("%+v → %d", c, w.Code)
		}
	}
}
