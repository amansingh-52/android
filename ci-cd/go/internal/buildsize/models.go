package build_size

type BuildSize struct {
	DevRelease    string `json:"dev_release"`
	DevDebug      string `json:"dev_debug"`
	BetaRelease   string `json:"beta_release"`
	NormalRelease string `json:"normal_release"`
}

type ReleaseWrapper struct {
	Prod BuildSize `json:"prod"`
	Beta BuildSize `json:"beta"`
	Lit  BuildSize `json:"lit"`
}
