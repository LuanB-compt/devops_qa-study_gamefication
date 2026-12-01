<script setup>
import { ref, onMounted } from 'vue'
import { cadastrarColaborador, listarColaboradores, buscarColaborador } from '../api'

// RF01: cadastro e consulta de colaboradores. Sem regra de negocio: as validacoes
// (obrigatorios, e-mail, matricula repetida) sao da API, e a mensagem dela e exibida.
const matricula = ref('')
const nome = ref('')
const email = ref('')
const cargo = ref('')
const enviando = ref(false)
const mensagem = ref('')
const tipoMensagem = ref('sucesso')

const colaboradores = ref([])
const carregando = ref(false)
const erroLista = ref('')

const idBusca = ref('')
const encontrado = ref(null)
const erroBusca = ref('')

async function carregar() {
  carregando.value = true
  erroLista.value = ''
  try {
    colaboradores.value = await listarColaboradores()
  } catch (e) {
    erroLista.value = e.message || 'Nao foi possivel carregar os colaboradores.'
  } finally {
    carregando.value = false
  }
}

async function cadastrar() {
  enviando.value = true
  mensagem.value = ''
  try {
    const criado = await cadastrarColaborador(matricula.value, nome.value, email.value, cargo.value)
    mensagem.value = `Colaborador cadastrado com id ${criado.id}.`
    tipoMensagem.value = 'sucesso'
    matricula.value = ''
    nome.value = ''
    email.value = ''
    cargo.value = ''
    await carregar()
  } catch (e) {
    mensagem.value = e.message || 'Ocorreu um erro.'
    tipoMensagem.value = 'erro'
  } finally {
    enviando.value = false
  }
}

async function buscar() {
  encontrado.value = null
  erroBusca.value = ''
  if (!idBusca.value) {
    erroBusca.value = 'Informe o id.'
    return
  }
  try {
    encontrado.value = await buscarColaborador(idBusca.value)
  } catch (e) {
    erroBusca.value = e.status === 404 ? 'Colaborador nao encontrado.' : (e.message || 'Ocorreu um erro.')
  }
}

onMounted(carregar)
</script>

<template>
  <section class="card">
    <h2>Colaboradores</h2>
    <h3>Cadastrar colaborador</h3>

    <form class="linha" @submit.prevent="cadastrar">
      <div class="campo">
        <label for="colab-matricula">Matricula</label>
        <input id="colab-matricula" v-model="matricula" placeholder="ex: M-001" />
      </div>
      <div class="campo">
        <label for="colab-nome">Nome</label>
        <input id="colab-nome" v-model="nome" placeholder="ex: Ana Souza" />
      </div>
      <div class="campo">
        <label for="colab-email">E-mail</label>
        <input id="colab-email" v-model="email" type="email" placeholder="ex: ana@empresa.com" />
      </div>
      <div class="campo">
        <label for="colab-cargo">Cargo (opcional)</label>
        <input id="colab-cargo" v-model="cargo" placeholder="ex: Analista" />
      </div>
      <button class="acao" type="submit" :disabled="enviando">
        {{ enviando ? 'Enviando...' : 'Cadastrar' }}
      </button>
    </form>

    <p v-if="mensagem" class="mensagem" :class="tipoMensagem">{{ mensagem }}</p>
  </section>

  <section class="card">
    <h2>Consultar por id</h2>
    <form class="linha" @submit.prevent="buscar">
      <div class="campo">
        <label for="colab-id">Id</label>
        <input id="colab-id" v-model="idBusca" type="number" min="1" style="min-width: 90px;" />
      </div>
      <button class="acao secundaria" type="submit">Buscar</button>
    </form>

    <p v-if="erroBusca" class="mensagem erro">{{ erroBusca }}</p>

    <table v-if="encontrado">
      <thead>
        <tr><th>Id</th><th>Matricula</th><th>Nome</th><th>E-mail</th><th>Cargo</th></tr>
      </thead>
      <tbody>
        <tr>
          <td>{{ encontrado.id }}</td>
          <td>{{ encontrado.matricula }}</td>
          <td>{{ encontrado.nome }}</td>
          <td>{{ encontrado.email }}</td>
          <td>{{ encontrado.cargo || '-' }}</td>
        </tr>
      </tbody>
    </table>
  </section>

  <section class="card">
    <div class="card-header">
      <h2>Colaboradores cadastrados</h2>
      <button class="acao secundaria" @click="carregar" :disabled="carregando">
        {{ carregando ? 'Atualizando...' : 'Atualizar' }}
      </button>
    </div>

    <p v-if="erroLista" class="mensagem erro">{{ erroLista }}</p>

    <p v-if="!carregando && !erroLista && colaboradores.length === 0" class="vazio">
      Nenhum colaborador cadastrado ainda.
    </p>

    <table v-if="colaboradores.length > 0">
      <thead>
        <tr><th>Id</th><th>Matricula</th><th>Nome</th><th>E-mail</th><th>Cargo</th></tr>
      </thead>
      <tbody>
        <tr v-for="colaborador in colaboradores" :key="colaborador.id">
          <td>{{ colaborador.id }}</td>
          <td>{{ colaborador.matricula }}</td>
          <td>{{ colaborador.nome }}</td>
          <td>{{ colaborador.email }}</td>
          <td>{{ colaborador.cargo || '-' }}</td>
        </tr>
      </tbody>
    </table>
  </section>
</template>
