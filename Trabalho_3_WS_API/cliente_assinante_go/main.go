package main

import (
	"bufio"
	"encoding/json"
	"fmt"
	"io"
	"net/http"
	"net/url"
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

func buscarProntuario(email string) (*Prontuario, error) {
	if email == "" {
		return nil, fmt.Errorf("informe o e-mail do paciente")
	}

	endpoint := fmt.Sprintf("%s/prontuarios/email?email=%s", baseURL, url.QueryEscape(email))
	resp, err := http.Get(endpoint)
	if err != nil {
		return nil, fmt.Errorf("falha de rede: %w", err)
	}
	defer resp.Body.Close()

	corpo, err := io.ReadAll(resp.Body)
	if err != nil {
		return nil, fmt.Errorf("não foi possível ler a resposta: %w", err)
	}
	if resp.StatusCode == http.StatusNotFound {
		return nil, fmt.Errorf("nenhum paciente encontrado com esse e-mail")
	}
	if resp.StatusCode != http.StatusOK {
		return nil, fmt.Errorf("servidor respondeu com status %d: %s", resp.StatusCode, strings.TrimSpace(string(corpo)))
	}

	var prontuario Prontuario
	if err := json.Unmarshal(corpo, &prontuario); err != nil {
		return nil, fmt.Errorf("resposta inválida do servidor: %w", err)
	}
	return &prontuario, nil
}

func consultarProntuario(email string) {
	prontuario, err := buscarProntuario(email)
	if err != nil {
		fmt.Printf("[ERRO] %v\n", err)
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
	emailPaciente := ""
	for {
		fmt.Println("\n=========================================")
		fmt.Println(" PORTAL DO PACIENTE")
		if emailPaciente == "" {
			fmt.Println(" E-mail informado: nenhum")
		} else {
			fmt.Printf(" E-mail informado: %s\n", emailPaciente)
		}
		fmt.Println("=========================================")
		fmt.Println("1. Informar ou trocar e-mail do paciente")
		fmt.Println("2. Consultar meu prontuário")
		fmt.Println("0. Sair")

		switch lerLinha("Escolha uma opção: ") {
		case "1":
			emailInformado := lerLinha("E-mail do paciente: ")
			prontuario, err := buscarProntuario(emailInformado)
			if err != nil {
				fmt.Printf("[ERRO] %v\n", err)
				continue
			}
			emailPaciente = emailInformado
			fmt.Printf("[SUCESSO] Paciente localizado. Prontuário #%s disponível.\n", prontuario.ID)
		case "2":
			consultarProntuario(emailPaciente)
		case "0":
			os.Exit(0)
		default:
			fmt.Println("Opção inválida.")
		}
	}
}
