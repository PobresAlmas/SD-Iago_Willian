package main

import (
	"bufio"
	"encoding/json"
	"fmt"
	"io"
	"net/http"
	"os"
	"strings"
)

const baseURL = "http://localhost:8080/api"

type Atendimento struct {
	ID           string `json:"id"`
	Profissional string `json:"profissional"`
	Descricao    string `json:"descricao"`
	Diagnostico  string `json:"diagnostico"`
	Medicamentos string `json:"medicamentos"`
	DataHora     string `json:"dataHora"`
}

type Prontuario struct {
	ID           string        `json:"id"`
	PacienteID   string        `json:"pacienteId"`
	Atendimentos []Atendimento `json:"atendimentos"`
}

var reader = bufio.NewReader(os.Stdin)

func lerLinha(prompt string) string {
	fmt.Print(prompt)
	texto, _ := reader.ReadString('\n')
	return strings.TrimSpace(texto)
}

func consultarProntuario(pacienteID string) {
	if pacienteID == "" {
		fmt.Println("Informe primeiro o UUID do paciente.")
		return
	}

	url := fmt.Sprintf("%s/prontuarios/paciente/%s", baseURL, pacienteID)
	resp, err := http.Get(url)
	if err != nil {
		fmt.Printf("[FALHA DE REDE] %v\n", err)
		return
	}
	defer resp.Body.Close()

	corpo, err := io.ReadAll(resp.Body)
	if err != nil {
		fmt.Printf("[ERRO] Não foi possível ler a resposta: %v\n", err)
		return
	}
	if resp.StatusCode != http.StatusOK {
		fmt.Printf("[ERRO %d] Paciente ou prontuário não encontrado. Confira o UUID.\n", resp.StatusCode)
		return
	}

	var prontuario Prontuario
	if err := json.Unmarshal(corpo, &prontuario); err != nil {
		fmt.Printf("[ERRO] Resposta inválida do servidor: %v\n", err)
		return
	}

	fmt.Printf("\n--- Meu Prontuário #%s ---\n", prontuario.ID)
	if len(prontuario.Atendimentos) == 0 {
		fmt.Println("Nenhum atendimento registrado.")
		return
	}
	for _, atendimento := range prontuario.Atendimentos {
		fmt.Printf("\n[%s] Atendimento #%s\nProfissional: %s\nDescrição: %s\nDiagnóstico: %s\nMedicamentos: %s\n",
			atendimento.DataHora, atendimento.ID, atendimento.Profissional, atendimento.Descricao,
			atendimento.Diagnostico, atendimento.Medicamentos)
	}
}

func main() {
	pacienteID := ""
	for {
		fmt.Println("\n=========================================")
		fmt.Println(" PORTAL DO PACIENTE (GO)")
		if pacienteID == "" {
			fmt.Println(" UUID informado: nenhum")
		} else {
			fmt.Printf(" UUID informado: %s\n", pacienteID)
		}
		fmt.Println("=========================================")
		fmt.Println("1. Informar ou trocar UUID do paciente")
		fmt.Println("2. Consultar meu prontuário")
		fmt.Println("0. Sair")

		switch lerLinha("Escolha uma opção: ") {
		case "1":
			pacienteID = lerLinha("UUID do paciente: ")
		case "2":
			consultarProntuario(pacienteID)
		case "0":
			os.Exit(0)
		default:
			fmt.Println("Opção inválida.")
		}
	}
}
