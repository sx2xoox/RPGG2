//go:build !windows

package main

import (
	"errors"
	"fmt"
	"os"
	"os/exec"
	"path/filepath"
	"runtime"
)

func homeDir() string {
	h, _ := os.UserHomeDir()
	if runtime.GOOS == "darwin" {
		return filepath.Join(h, "Library", "Application Support", "GuryongGangho")
	}
	return filepath.Join(h, ".guryong-gangho")
}

func minecraftDir() string {
	h, _ := os.UserHomeDir()
	if runtime.GOOS == "darwin" {
		return filepath.Join(h, "Library", "Application Support", "minecraft")
	}
	return filepath.Join(h, ".minecraft")
}

func alert(s string) { fmt.Fprintln(os.Stderr, s) }

func openWindow(url, data string) error {
	if runtime.GOOS == "darwin" {
		if _, err := os.Stat("/Applications/Google Chrome.app"); err == nil {
			return exec.Command("open", "-na", "Google Chrome", "--args", "--app="+url, "--window-size=1000,640", "--user-data-dir="+data, "--no-first-run").Start()
		}
		return exec.Command("open", url).Start()
	}
	for _, b := range []string{"google-chrome", "chromium", "microsoft-edge"} {
		if p, err := exec.LookPath(b); err == nil {
			return exec.Command(p, "--app="+url, "--window-size=1000,640", "--user-data-dir="+data, "--no-first-run").Start()
		}
	}
	return exec.Command("xdg-open", url).Start()
}

func openMinecraft() error {
	if runtime.GOOS == "darwin" {
		return exec.Command("open", "-a", "Minecraft").Run()
	}
	if p, err := exec.LookPath("minecraft-launcher"); err == nil {
		return exec.Command(p).Start()
	}
	return errors.New("없음")
}

func launcherRunning() bool { return false }
