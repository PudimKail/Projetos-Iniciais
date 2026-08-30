import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ProdutorService {

    private final List<Produtor> produtores = new ArrayList<>();
    private final Path dataPath = new File("produtores.csv").toPath();

    public ProdutorService(){
        loadFromFile();
    }

    // CSV format: nome|cpf|telefone|cidade|estado|nomePropriedade
    private String escape(String s){
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("|", "\\|").replace("\n", "\\n");
    }

    private String unescape(String s){
        if (s == null) return "";
        return s.replace("\\n", "\n").replace("\\|", "|").replace("\\\\", "\\");
    }

    private synchronized void loadFromFile(){
        try{
            if (!Files.exists(dataPath)) return;
            try (BufferedReader br = new BufferedReader(new FileReader(dataPath.toFile()))){
                String line;
                produtores.clear();
                while ((line = br.readLine()) != null){
                    String[] parts = splitLine(line);
                    if (parts.length >= 6){
                        Produtor p = new Produtor(
                                unescape(parts[0]),
                                unescape(parts[1]),
                                unescape(parts[2]),
                                unescape(parts[3]),
                                unescape(parts[4]),
                                unescape(parts[5])
                        );
                        produtores.add(p);
                    }
                }
            }
        } catch (IOException e){
            System.out.println("Aviso: falha ao ler arquivo de dados: " + e.getMessage());
        }
    }

    private String[] splitLine(String line){
        List<String> parts = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean esc = false;
        for (int i=0;i<line.length();i++){
            char c = line.charAt(i);
            if (esc){
                cur.append(c);
                esc = false;
            } else if (c == '\\'){
                esc = true;
            } else if (c == '|'){
                parts.add(cur.toString());
                cur.setLength(0);
            } else {
                cur.append(c);
            }
        }
        parts.add(cur.toString());
        return parts.toArray(new String[0]);
    }

    private synchronized void saveToFile(){
        try{
            Path tmp = new File("produtores.csv.tmp").toPath();
            try (FileWriter fw = new FileWriter(tmp.toFile())){
                for (Produtor p : produtores){
                    String line = escape(p.getNome()) + "|" +
                            escape(p.getCpf()) + "|" +
                            escape(p.getTelefone()) + "|" +
                            escape(p.getCidade()) + "|" +
                            escape(p.getEstado()) + "|" +
                            escape(p.getNomePropriedade()) + "\n";
                    fw.write(line);
                }
            }
            Files.move(tmp, dataPath, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e){
            System.out.println("Aviso: falha ao salvar arquivo de dados: " + e.getMessage());
        }
    }

    public synchronized List<Produtor> findAll(){
        return Collections.unmodifiableList(new ArrayList<>(produtores));
    }

    public synchronized Produtor findByCpf(String cpf){
        if (cpf == null) return null;
        for (Produtor p : produtores){
            if (cpf.equals(p.getCpf())) return p;
        }
        return null;
    }

    public synchronized boolean add(Produtor produtor){
        if (produtor == null || produtor.getCpf() == null) return false;
        if (findByCpf(produtor.getCpf()) != null) return false; // evita CPF duplicado
        produtores.add(produtor);
        saveToFile();
        return true;
    }

    public synchronized boolean update(String cpf, Produtor novosDados){
        Produtor existente = findByCpf(cpf);
        if (existente == null) return false;
        if (novosDados.getCpf() != null && !novosDados.getCpf().equals(cpf)){
            if (findByCpf(novosDados.getCpf()) != null) return false;
        }
        existente.setNome(novosDados.getNome());
        existente.setCpf(novosDados.getCpf());
        existente.setTelefone(novosDados.getTelefone());
        existente.setCidade(novosDados.getCidade());
        existente.setEstado(novosDados.getEstado());
        existente.setNomePropriedade(novosDados.getNomePropriedade());
        saveToFile();
        return true;
    }

    public synchronized boolean delete(String cpf){
        Produtor existente = findByCpf(cpf);
        if (existente == null) return false;
        boolean removed = produtores.remove(existente);
        if (removed) saveToFile();
        return removed;
    }

    // Compatibilidade com Main antigo
    public void cadastrar(Produtor produtor){ add(produtor); }
    public void listar(){ for (Produtor p : findAll()) System.out.println(p); }
}
