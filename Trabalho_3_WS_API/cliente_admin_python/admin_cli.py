import sys

import requests

BASE_URL = "http://localhost:8080/api"


def cadastrar_paciente():
    print("\n--- Cadastrar Paciente ---")
    payload = {
        "nome": input("Nome: "),
        "idade": int(input("Idade: ")),
        "email": input("E-mail: "),
    }
    resp = requests.post(f"{BASE_URL}/pacientes", json=payload)
    if resp.status_code == 201:
        paciente = resp.json()
        print(f"[SUCESSO] Paciente cadastrado! ID: {paciente['id']} | Nome: {paciente['nome']}")
        print("Um prontuário foi criado automaticamente.")
    else:
        print(f"[ERRO {resp.status_code}] {resp.text}")


def listar_pacientes():
    resp = requests.get(f"{BASE_URL}/pacientes")
    if resp.status_code == 200:
        pacientes = resp.json()
        print("\n--- Pacientes ---")
        if not pacientes:
            print("Nenhum paciente cadastrado.")
        for paciente in pacientes:
            print(f"ID: {paciente['id']} | {paciente['nome']} | {paciente['idade']} anos | {paciente.get('email', '')}")
    else:
        print(f"[ERRO {resp.status_code}] {resp.text}")


def registrar_atendimento():
    print("\n--- Registrar Atendimento ---")
    paciente_id = input("UUID do paciente: ").strip()
    payload = {
        "profissional": input("Profissional de saúde: "),
        "descricao": input("Descrição do atendimento: "),
        "diagnostico": input("Diagnóstico: "),
        "medicamentos": input("Medicamentos: "),
    }
    resp = requests.post(f"{BASE_URL}/prontuarios/paciente/{paciente_id}/atendimentos", json=payload)
    if resp.status_code == 201:
        atendimento = resp.json()
        print(f"[SUCESSO] Atendimento #{atendimento['id']} registrado em {atendimento['dataHora']}.")
    else:
        print(f"[ERRO {resp.status_code}] {resp.text}")


def consultar_prontuario():
    paciente_id = input("UUID do paciente: ").strip()
    resp = requests.get(f"{BASE_URL}/prontuarios/paciente/{paciente_id}")
    if resp.status_code == 200:
        prontuario = resp.json()
        print(f"\n--- Prontuário #{prontuario['id']} | Paciente #{prontuario['pacienteId']} ---")
        if not prontuario["atendimentos"]:
            print("Nenhum atendimento registrado.")
        for atendimento in prontuario["atendimentos"]:
            print(f"\n[{atendimento['dataHora']}] Atendimento #{atendimento['id']}")
            print(f"Profissional: {atendimento.get('profissional', '')}")
            print(f"Descrição: {atendimento.get('descricao', '')}")
            print(f"Diagnóstico: {atendimento.get('diagnostico', '')}")
            print(f"Medicamentos: {atendimento.get('medicamentos', '')}")
    else:
        print(f"[ERRO {resp.status_code}] {resp.text or 'Paciente ou prontuário não encontrado.'}")


def menu():
    while True:
        print("\n=========================================")
        print(" PAINEL ADMINISTRATIVO HOSPITALAR (PYTHON)")
        print("=========================================")
        print("1. Cadastrar paciente")
        print("2. Listar pacientes")
        print("3. Registrar atendimento")
        print("4. Consultar prontuário")
        print("0. Sair")
        opcao = input("Escolha uma opção: ")
        try:
            if opcao == "1":
                cadastrar_paciente()
            elif opcao == "2":
                listar_pacientes()
            elif opcao == "3":
                registrar_atendimento()
            elif opcao == "4":
                consultar_prontuario()
            elif opcao == "0":
                sys.exit(0)
            else:
                print("Opção inválida.")
        except requests.exceptions.ConnectionError:
            print(f"[FALHA DE REDE] Não foi possível conectar ao servidor em {BASE_URL}")
        except ValueError:
            print("Informe uma idade numérica válida.")


if __name__ == "__main__":
    menu()
