<script setup>
import { ref, onMounted } from 'vue'
import { cadastrarCursoCatalogo, listarCatalogo, buscarCursoCatalogo } from '../api'

// RF01: cadastro e consulta do catalogo de cursos. Sem regra de negocio: as validacoes
// (codigo, carga horaria, codigo repetido) sao da API, e a mensagem dela e exibida.
const codigo = ref('')
const titulo = ref('')
const descricao = ref('')
const cargaHoraria = ref('')
const enviando = ref(false)
const mensagem = ref('')
const tipoMensagem = ref('sucesso')

const cursos = ref([])
const carregando = ref(false)
const erroLista = ref('')

const idBusca = ref('')
const encontrado = ref(null)
const erroBusca = ref('')

async function carregar() {
  carregando.value = true
  erroLista.value = ''
  try {
    cursos.value = await listarCatalogo()
  } catch (e) {
    erroLista.value = e.message || 'Nao foi possivel carregar o catalogo.'
  } finally {
    carregando.value = false
  }
}

async function cadastrar() {
  enviando.value = true
  mensagem.value = ''
  try {
    // Campo vazio vai como null: a API responde 400 com a mensagem do dominio.
    const horas = cargaHoraria.value === '' ? null : Number(cargaHoraria.value)
    const criado = await cadastrarCursoCatalogo(codigo.value, titulo.value, descricao.value, horas)
    mensagem.value = `Curso ${criado.codigo} cadastrado com id ${criado.id}.`
    tipoMensagem.value = 'sucesso'
    codigo.value = ''
    titulo.value = ''
    descricao.value = ''
    cargaHoraria.value = ''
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
    encontrado.value = await buscarCursoCatalogo(idBusca.value)
  } catch (e) {
    erroBusca.value = e.status === 404 ? 'Curso nao encontrado no catalogo.' : (e.message || 'Ocorreu um erro.')
  }
}

onMounted(carregar)
</script>

<template>
  <section class="card">
    <h2>Catalogo de Cursos</h2>
    <h3>Cadastrar curso no catalogo</h3>

    <form class="linha" @submit.prevent="cadastrar">
      <div class="campo">
        <label for="cat-codigo">Codigo</label>
        <input id="cat-codigo" v-model="codigo" placeholder="ex: JAVA-01" />
      </div>
      <div class="campo">
        <label for="cat-titulo">Titulo</label>
        <input id="cat-titulo" v-model="titulo" placeholder="ex: Java Basico" />
      </div>
      <div class="campo">
        <label for="cat-descricao">Descricao (opcional)</label>
        <input id="cat-descricao" v-model="descricao" placeholder="ex: Introducao a Java" />
      </div>
      <div class="campo">
        <label for="cat-carga">Carga horaria (h)</label>
        <input id="cat-carga" v-model="cargaHoraria" type="number" step="1" min="1" style="min-width: 90px;" />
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
        <label for="cat-id">Id</label>
        <input id="cat-id" v-model="idBusca" type="number" min="1" style="min-width: 90px;" />
      </div>
      <button class="acao secundaria" type="submit">Buscar</button>
    </form>

    <p v-if="erroBusca" class="mensagem erro">{{ erroBusca }}</p>

    <table v-if="encontrado">
      <thead>
        <tr><th>Id</th><th>Codigo</th><th>Titulo</th><th>Descricao</th><th>Carga horaria</th></tr>
      </thead>
      <tbody>
        <tr>
          <td>{{ encontrado.id }}</td>
          <td>{{ encontrado.codigo }}</td>
          <td>{{ encontrado.titulo }}</td>
          <td>{{ encontrado.descricao || '-' }}</td>
          <td>{{ encontrado.cargaHoraria }} h</td>
        </tr>
      </tbody>
    </table>
  </section>

  <section class="card">
    <div class="card-header">
      <h2>Cursos do catalogo</h2>
      <button class="acao secundaria" @click="carregar" :disabled="carregando">
        {{ carregando ? 'Atualizando...' : 'Atualizar' }}
      </button>
    </div>

    <p v-if="erroLista" class="mensagem erro">{{ erroLista }}</p>

    <p v-if="!carregando && !erroLista && cursos.length === 0" class="vazio">
      Nenhum curso cadastrado no catalogo ainda.
    </p>

    <table v-if="cursos.length > 0">
      <thead>
        <tr><th>Id</th><th>Codigo</th><th>Titulo</th><th>Descricao</th><th>Carga horaria</th></tr>
      </thead>
      <tbody>
        <tr v-for="curso in cursos" :key="curso.id">
          <td>{{ curso.id }}</td>
          <td>{{ curso.codigo }}</td>
          <td>{{ curso.titulo }}</td>
          <td>{{ curso.descricao || '-' }}</td>
          <td>{{ curso.cargaHoraria }} h</td>
        </tr>
      </tbody>
    </table>
  </section>
</template>
