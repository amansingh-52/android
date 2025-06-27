package main

import (
	"fmt"
	buildsize "utils/internal/buildsize"
)

func main() {

	config := buildsize.NewConfiguration()

	if err := buildsize.ExecuteOperation(config); err != nil {
		fmt.Printf("Error executing operation: %v\n", err)
		return
	}

	fmt.Println("Operation completed successfully")
}
