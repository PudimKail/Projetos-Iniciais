async function fetchProdutores(){
  const res = await fetch('/produtores');
  if (!res.ok) return [];
  return await res.json();
}

function renderLista(items){
  const ul = document.getElementById('produtores');
  ul.innerHTML = '';
  items.forEach(p => {
    const li = document.createElement('li');
    li.textContent = `${p.nome} - CPF: ${p.cpf} - ${p.cidade}/${p.estado} - ${p.nomePropriedade}`;

    const btnDel = document.createElement('button');
    btnDel.textContent = 'Excluir';
    btnDel.onclick = async () => {
      if (!confirm('Excluir produtor ' + p.nome + '?')) return;
      const res = await fetch('/produtores/' + encodeURIComponent(p.cpf), { method: 'DELETE' });
      if (res.ok) loadAndRender(); else alert('Falha ao excluir');
    };

    const btnEdit = document.createElement('button');
    btnEdit.textContent = 'Editar';
    btnEdit.onclick = () => {
      // preencher formulário com dados para editar
      const form = document.getElementById('form-cadastrar');
      form.nome.value = p.nome;
      form.cpf.value = p.cpf;
      form.telefone.value = p.telefone;
      form.cidade.value = p.cidade;
      form.estado.value = p.estado;
      form.nomePropriedade.value = p.nomePropriedade;
      form.dataset.originalCpf = p.cpf; // mark as editing
    };

    li.appendChild(document.createTextNode(' '));
    li.appendChild(btnEdit);
    li.appendChild(document.createTextNode(' '));
    li.appendChild(btnDel);
    ul.appendChild(li);
  });
}

async function loadAndRender(){
  const items = await fetchProdutores();
  renderLista(items);
}

document.getElementById('btn-refresh').addEventListener('click', loadAndRender);

document.getElementById('form-cadastrar').addEventListener('submit', async (e) =>{
  e.preventDefault();
  const form = e.target;
  const params = new URLSearchParams();
  params.append('nome', form.nome.value);
  params.append('cpf', form.cpf.value);
  params.append('telefone', form.telefone.value);
  params.append('cidade', form.cidade.value);
  params.append('estado', form.estado.value);
  params.append('nomePropriedade', form.nomePropriedade.value);

  const originalCpf = form.dataset.originalCpf || '';
  let res;
  if (originalCpf) {
    // update
    res = await fetch('/produtores/' + encodeURIComponent(originalCpf), {
      method: 'PUT',
      headers: {'Content-Type':'application/x-www-form-urlencoded; charset=UTF-8'},
      body: params.toString()
    });
  } else {
    // create
    res = await fetch('/produtores', {
      method: 'POST',
      headers: {'Content-Type':'application/x-www-form-urlencoded; charset=UTF-8'},
      body: params.toString()
    });
  }

  const msg = document.getElementById('mensagem');
  if (res.ok) {
    msg.textContent = originalCpf ? 'Atualizado com sucesso' : 'Cadastrado com sucesso';
    form.reset();
    delete form.dataset.originalCpf;
    loadAndRender();
  } else {
    msg.textContent = 'Falha ao salvar (CPF duplicado ou dados inválidos)';
  }
});

document.getElementById('btn-buscar').addEventListener('click', async () =>{
  const cpf = document.getElementById('buscar-cpf').value.trim();
  if (!cpf) return;
  const res = await fetch('/produtores/' + encodeURIComponent(cpf));
  const pre = document.getElementById('resultado-busca');
  if (res.ok){
    const p = await res.json();
    pre.textContent = JSON.stringify(p, null, 2);
  } else {
    pre.textContent = 'Produtor não encontrado';
  }
});

// inicializar
loadAndRender();
