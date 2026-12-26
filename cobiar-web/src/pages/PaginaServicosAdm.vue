
<template>
  <q-page class="pagina-servicos q-pa-lg">
    <!-- Cabeçalho -->
    <div class="cabecalho-pagina q-mb-lg">
      <div>
        <h4 class="titulo-pagina">Nossos serviços</h4>
        <p class="subtitulo-pagina">
          Explore o catálogo do Cobiar e confira os serviços oferecidos pelo salão.
        </p>
      </div>
    </div>

    <!-- Divisão principal: catálogo e serviços do salão -->
    <div class="row q-col-gutter-lg">

      <!-- COLUNA ESQUERDA: CATÁLOGO (75%) -->
      <div class="col-12 col-md-9">
        <q-card flat bordered class="painel-catalogo">

          <q-card-section class="cabecalho-painel">
            <div>
              <div class="texto-secao">Catálogo de serviços</div>
              <div class="texto-apoio">
                Conheça os serviços disponíveis na plataforma.
              </div>
            </div>

            <q-input
            v-model="buscaCatalogo"
            outlined
            dense
            rounded
            placeholder="Buscar serviço..."
            class="campo-busca"
            >
            <template #prepend>
                <q-icon name="search" />
            </template>
            </q-input>
          </q-card-section>

          <q-separator />

          <q-card-section>
            <div class="grid-catalogo">

              <q-card
                v-for="servico in servicosFiltrados"
                :key="servico.id"
                flat
                bordered
                class="card-catalogo"
              >
                <!-- Imagem do serviço -->
                <div class="imagem-servico">
                  <q-img
                    v-if="servico.imagem"
                    :src="servico.imagem"
                    :alt="servico.nome"
                    fit="cover"
                    class="imagem-card"
                  />

                  <div v-else class="imagem-padrao">
                    <q-icon
                      name="content_cut"
                      size="42px"
                    />
                  </div>
                </div>

                <!-- Informações -->
                <q-card-section class="conteudo-card">
                  <div class="nome-servico">
                    {{ servico.nome }}
                  </div>

                  <div class="descricao-servico">
                    {{ servico.descricao }}
                  </div>
                </q-card-section>

              </q-card>

            </div>

            <!-- Carregamento -->
            <div v-if="carregandoCatalogo" class="mensagem-vazia">
              <q-spinner size="36px" color="primary" />
              <p>Carregando catálogo...</p>
            </div>

            <!-- Erro -->
            <div v-else-if="erroCatalogo" class="mensagem-vazia">
              <q-icon name="error_outline" size="36px" />
              <p>{{ erroCatalogo }}</p>
            </div>

            <!-- Nenhum resultado -->
            <div
              v-else-if="servicosFiltrados.length === 0"
              class="mensagem-vazia"
            >
              <q-icon name="search_off" size="36px" />
              <p>Nenhum serviço encontrado.</p>
            </div>

          </q-card-section>
        </q-card>
      </div>

      <!-- COLUNA DIREITA: SERVIÇOS DO SALÃO (25%) -->
      <div class="col-12 col-md-3">
        <q-card flat bordered class="painel-salao">

          <q-card-section class="cabecalho-painel">
            <div>
              <div class="texto-secao">Serviços do salão</div>
              <div class="texto-apoio">
                Serviços cadastrados pelo estabelecimento.
              </div>
            </div>

            <q-icon
              name="storefront"
              size="22px"
              class="icone-salao"
            />
          </q-card-section>

          <q-separator />

          <q-card-section class="lista-servicos-salao">
            <div v-if="carregandoSalao" class="mensagem-vazia">
              <q-spinner size="36px" color="primary" />
              <p>Carregando serviços...</p>
            </div>

            <div v-else-if="erroSalao" class="mensagem-vazia">
              <q-icon name="error_outline" size="36px" />
              <p>{{ erroSalao }}</p>
            </div>
            <div
              v-for="servico in servicosSalao"
              :key="servico.id"
              v-show="!carregandoSalao && !erroSalao"
              class="item-servico-salao"
            >
              <div class="icone-servico">
                <q-icon :name="servico.icone" size="23px" />
              </div>

              <div class="informacoes-salao">
                <div class="nome-servico-salao">
                  {{ servico.nome }}
                </div>

                <div class="detalhes-servico">
                  {{ formatarPreco(servico.preco) }}
                  <span>·</span>
                  {{ servico.duracao }} min
                </div>
              </div>
            </div>

            <div
              v-if="!carregandoSalao && !erroSalao && servicosSalao.length === 0"
              class="mensagem-vazia"
            >
              <q-icon name="content_cut" size="36px" />
              <p>Nenhum serviço cadastrado.</p>
            </div>

          </q-card-section>
        </q-card>
      </div>

    </div>
  </q-page>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { keycloak } from '../boot/keycloak.js'

// Busca do catálogo
const buscaCatalogo = ref('')

// Controle da consulta
const carregandoCatalogo = ref(false)
const erroCatalogo = ref('')

// Catálogo: agora será preenchido pelo backend.
const catalogo = ref([])

// Serviços do salão: permanecem com dados de exemplo por enquanto.
const servicosSalao = ref([])
const carregandoSalao = ref(false)
const erroSalao = ref('')


async function carregarServicosSalao() {
  carregandoSalao.value = true
  erroSalao.value = ''

  try {
    // ID temporário para teste.
    // Depois vamos substituir pelo salão selecionado pelo administrador.
    const cdSalao = 1

    // Atualiza o token caso esteja próximo de expirar.
    await keycloak.updateToken(30)

    const resposta = await fetch(
      `http://localhost:8080/api/saloes/${cdSalao}/servicos`,
      {
        method: 'GET',
        headers: {
          Authorization: `Bearer ${keycloak.token}`
        }
      }
    )

    if (!resposta.ok) {
      throw new Error(`Erro HTTP: ${resposta.status}`)
    }

    const dados = await resposta.json()

    servicosSalao.value = dados.map(servico => ({
      id: servico.cdServico ?? servico.id,
      nome: servico.nmServico ?? servico.nome,
      preco: servico.vlServico ?? servico.preco,
      duracao: servico.duracaoMinutos ?? servico.duracao,
      icone: 'content_cut'
    }))

  } catch (erro) {
    console.error('Erro ao carregar serviços do salão:', erro)
    erroSalao.value = 'Não foi possível carregar os serviços do salão.'
  } finally {
    carregandoSalao.value = false
  }
}


// Consulta os serviços cadastrados no catálogo do banco.
async function carregarCatalogo() {
  carregandoCatalogo.value = true
  erroCatalogo.value = ''

  try {
    const resposta = await fetch('http://localhost:8080/api/catalogo')

    if (!resposta.ok) {
      throw new Error(`Erro HTTP: ${resposta.status}`)
    }

    const dados = await resposta.json()

    // Adapta os nomes recebidos do Java aos nomes usados no template.
    catalogo.value = dados.map(servico => ({
      id: servico.cdCatalogo ?? servico.id,
      nome: servico.nmServico ?? servico.nome,
      descricao: servico.dsServico ?? servico['dsServiço'] ?? servico.descricao,
      imagem: servico.urlImagem ?? servico.imagem ?? null
    }))

  } catch (erro) {
    console.error('Erro ao carregar catálogo:', erro)
    erroCatalogo.value = 'Não foi possível carregar o catálogo de serviços.'
  } finally {
    carregandoCatalogo.value = false
  }
}

// Executa a consulta quando a página é aberta.
onMounted(() => {
  carregarCatalogo()
  carregarServicosSalao()
})

// Filtra o catálogo conforme o texto digitado.
const servicosFiltrados = computed(() => {
  const termo = buscaCatalogo.value.toLowerCase().trim()

  if (!termo) {
    return catalogo.value
  }

  return catalogo.value.filter(servico =>
    servico.nome?.toLowerCase().includes(termo)
  )
})

// Formata o preço para o padrão brasileiro.
function formatarPreco(valor) {
  return new Intl.NumberFormat('pt-BR', {
    style: 'currency',
    currency: 'BRL'
  }).format(valor)
}

</script>

<style scoped>
.pagina-servicos {
  background-color: #f5f1e9;
  min-height: 100%;
}

/* Cabeçalho da página */
.cabecalho-pagina {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.titulo-pagina {
  color: #493020;
  font-weight: 600;
  margin: 0 0 8px;
}

.subtitulo-pagina {
  color: #81766c;
  margin: 0;
  font-size: 15px;
}

/* Painéis principais */
.painel-catalogo,
.painel-salao {
  background-color: #fffdf9;
  border-color: #e8dfd3;
  border-radius: 18px;
  height: 100%;
  overflow: hidden;
}

.cabecalho-painel {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  min-height: 85px;
}

.texto-secao {
  color: #493020;
  font-size: 18px;
  font-weight: 600;
}

.texto-apoio {
  color: #998b7e;
  font-size: 13px;
  margin-top: 5px;
}

.campo-busca {
  width: 220px;
}

/* Catálogo: três cards por linha */
.grid-catalogo {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 16px;
}

.card-catalogo {
  background-color: #fffaf3;
  border-color: #eee4d7;
  border-radius: 14px;
  overflow: hidden;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.card-catalogo:hover {
  transform: translateY(-3px);
  box-shadow: 0 5px 15px rgba(73, 48, 32, 0.10);
}

.imagem-servico {
  height: 145px;
  background-color: #eee7dc;
}

.imagem-card {
  height: 100%;
  width: 100%;
}

.imagem-padrao {
  height: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
  color: #a17b42;
  background-color: #eee7dc;
}

.conteudo-card {
  padding: 14px;
  min-height: 105px;
}

.nome-servico {
  color: #493020;
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 8px;
}

.descricao-servico {
  color: #81766c;
  font-size: 13px;
  line-height: 1.5;
}

/* Serviços do salão */
.icone-salao {
  color: #a17b42;
}

.lista-servicos-salao {
  padding: 10px 16px;
}

.item-servico-salao {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 4px;
  border-bottom: 1px solid #eee7dc;
}

.item-servico-salao:last-child {
  border-bottom: none;
}

.icone-servico {
  width: 44px;
  height: 44px;
  min-width: 44px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f2efcf;
  color: #493020;
  border-radius: 13px;
}

.informacoes-salao {
  min-width: 0;
}

.nome-servico-salao {
  color: #493020;
  font-size: 14px;
  font-weight: 600;
  overflow-wrap: anywhere;
}

.detalhes-servico {
  color: #998b7e;
  font-size: 12px;
  margin-top: 5px;
}

.mensagem-vazia {
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  padding: 40px 10px;
  color: #a89989;
  text-align: center;
}

.mensagem-vazia p {
  margin: 10px 0 0;
  font-size: 14px;
}

/* Responsividade */
@media (max-width: 1023px) {
  .grid-catalogo {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 599px) {
  .pagina-servicos {
    padding: 16px !important;
  }

  .cabecalho-painel {
    align-items: flex-start;
    flex-direction: column;
  }

  .campo-busca {
    width: 100%;
  }

  .grid-catalogo {
    grid-template-columns: 1fr;
  }

  .imagem-servico {
    height: 180px;
  }
}
</style>
