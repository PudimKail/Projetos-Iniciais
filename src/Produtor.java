public class Produtor {
    private String nome;
    private String cpf;
    private String telefone;
    private String cidade;
    private String estado;
    private String nomePropriedade;

    public Produtor(String nome, String cpf, String telefone, String cidade,
                     String estado, String nomePropriedade) {
        this.nome = nome;
        this.cpf = cpf;
        this.telefone = telefone;
        this.cidade = cidade;
        this.estado = estado;
        this.nomePropriedade = nomePropriedade;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getCidade() {
        return cidade;
    }

    public void setCidade(String cidade) {
        this.cidade = cidade;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getNomePropriedade() {
        return nomePropriedade;
    }

    public void setNomePropriedade(String nomePropriedade) {
        this.nomePropriedade = nomePropriedade;
    }

    @Override
    public String toString() {
        return "\nNome: " + nome +
                "\nCpf: " + cpf +
                "\nTelefone: " + telefone +
                "\nCidade: " + cidade +
                "\nEstado: " + estado+
                "\nPropriedade: " + nomePropriedade;
    }
}
