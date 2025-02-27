package utils

type FileInfo struct {
	Name string `json:"name"`
	Path string `json:"path"`
	Size int64  `json:"size"`
}

type Unit string

const (
	KB Unit = "KB"
	MB Unit = "MB"
)
