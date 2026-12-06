# Funções comuns dos hooks. Não é um hook: os outros scripts carregam este com ". _run.sh".

repo_root=$(git rev-parse --show-toplevel)

# run_step "título" comando args...
# Roda o comando em silêncio. Se passar, imprime "ok". Se falhar, mostra o final da saída
# (onde o Maven e o Vitest listam o teste que falhou) e devolve o código de erro do comando.
run_step() {
	title=$1
	shift
	log=$(mktemp)
	printf '%s... ' "$title"
	# O código de saída é guardado logo depois do comando: depois de um "if" sem "else"
	# o "$?" viraria 0 e o hook deixaria o erro passar.
	"$@" >"$log" 2>&1
	status=$?
	if [ "$status" -eq 0 ]; then
		echo "ok"
		rm -f "$log"
		return 0
	fi
	echo "FALHOU"
	echo
	tail -n 40 "$log"
	rm -f "$log"
	echo
	return "$status"
}
