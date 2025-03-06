package utils

import (
	"os"
	"path/filepath"
	"regexp"
)

const kb = 1024
const mb = 1024 * 1024

func ListFilesMatchingPattern(rootDir, pattern string) ([]FileInfo, error) {
	var matchingFiles []FileInfo

	err := filepath.Walk(rootDir, func(path string, info os.FileInfo, err error) error {
		if err != nil {
			return err
		}

		matched, err := regexp.MatchString(pattern, info.Name())
		if err != nil {
			return err
		}

		if matched {
			info.Size()
			matchingFiles = append(matchingFiles, FileInfo{
				Name: info.Name(),
				Size: info.Size(),
				Path: path,
			})
		}

		return nil
	})

	return matchingFiles, err
}

func ConvertBytesTo(bytes int64, unit Unit) float64 {
	switch unit {
	case KB:
		return float64(bytes) / kb
	case MB:
		return float64(bytes) / mb
	default:
		return 0
	}
}

func ConvertKBtoMB(kb float64) float64 {
	return kb / 1024
}
