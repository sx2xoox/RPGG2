package main

import (
	"errors"
	"os"
	"os/exec"
	"path/filepath"
	"strings"
	"syscall"
	"unsafe"
)

func homeDir() string      { return filepath.Join(os.Getenv("APPDATA"), "GuryongGangho") }
func minecraftDir() string { return filepath.Join(os.Getenv("APPDATA"), ".minecraft") }

func alert(s string) {
	t, _ := syscall.UTF16PtrFromString("구룡강호")
	m, _ := syscall.UTF16PtrFromString(s)
	_, _, _ = syscall.NewLazyDLL("user32.dll").NewProc("MessageBoxW").Call(0, uintptr(unsafe.Pointer(m)), uintptr(unsafe.Pointer(t)), 0x30)
}

func quiet(name string, a ...string) *exec.Cmd {
	c := exec.Command(name, a...)
	c.SysProcAttr = &syscall.SysProcAttr{HideWindow: true, CreationFlags: 0x08000000}
	return c
}

func openWindow(url, data string) error {
	for _, base := range []string{os.Getenv("ProgramFiles(x86)"), os.Getenv("ProgramFiles"), os.Getenv("LOCALAPPDATA")} {
		for _, p := range []string{`Microsoft\Edge\Application\msedge.exe`, `Google\Chrome\Application\chrome.exe`} {
			exe := filepath.Join(base, p)
			if _, err := os.Stat(exe); base != "" && err == nil {
				return exec.Command(exe, "--app="+url, "--window-size=1000,640", "--user-data-dir="+data, "--no-first-run", "--no-default-browser-check").Start()
			}
		}
	}
	return quiet("rundll32", "url.dll,FileProtocolHandler", url).Start()
}

func openMinecraft() error {
	for _, p := range []string{
		filepath.Join(os.Getenv("ProgramFiles(x86)"), `Minecraft Launcher\MinecraftLauncher.exe`),
		filepath.Join(os.Getenv("ProgramFiles"), `Minecraft Launcher\MinecraftLauncher.exe`),
		`C:\XboxGames\Minecraft Launcher\Content\Minecraft.exe`,
	} {
		if _, err := os.Stat(p); err == nil && exec.Command(p).Start() == nil {
			return nil
		}
	}
	if m, _ := filepath.Glob(filepath.Join(os.Getenv("LOCALAPPDATA"), "Packages", "Microsoft.4297127D64EC6_*")); len(m) > 0 { // 스토어에서 받은 런처
		return quiet("explorer.exe", `shell:AppsFolder\`+filepath.Base(m[0])+"!Minecraft").Start()
	}
	return errors.New("없음")
}

func launcherRunning() bool {
	b, _ := quiet("tasklist", "/fo", "csv", "/nh").Output()
	return strings.Contains(string(b), "MinecraftLauncher.exe") || strings.Contains(string(b), `"Minecraft.exe"`)
}
