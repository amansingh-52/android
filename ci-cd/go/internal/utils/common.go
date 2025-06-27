package utils

import (
	"encoding/json"
	"log"
	"os"
	"strconv"
	"strings"
	"utils/internal/constants"
)

func ConvertToString[T any](value T) (string, error) {
	jsonData, err := json.Marshal(value)
	if err != nil {
		return "", err
	}
	return string(jsonData), nil
}

func GetPointer[T interface{}](val T) *T {
	return &val
}

func ConvertStringToInt64(number string) (i int64, err error) {
	return strconv.ParseInt(number, 10, 64)
}

func ConvertStringToFloat64(number string) (i float64, err error) {
	return strconv.ParseFloat(number, 64)
}

func GetEnv(key string) string {
	value := os.Getenv(key)
	log.Printf("Getting variable %s: %s", key, value)
	return value
}

func DetermineVariantFromFileName(fileName string) constants.BuildVariant {
	switch {
	case strings.Contains(fileName, "dev-debug"):
		return constants.DevDebug
	case strings.Contains(fileName, "dev-release"):
		return constants.DevRelease
	case strings.Contains(fileName, "normal-release"):
		return constants.NormalRelease
	case strings.Contains(fileName, "beta-release"):
		return constants.BetaRelease
	default:
		return ""
	}
}
