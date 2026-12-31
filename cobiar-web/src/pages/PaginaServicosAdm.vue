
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

            <!-- Catálogo de serviços -->
            <q-card-section v-else>
              <!-- Nenhum resultado -->
              <div
                v-if="servicosFiltrados.length === 0"
                class="mensagem-vazia"
              >
                <q-icon name="search_off" size="36px" />
                <p>Nenhum serviço encontrado.</p>
              </div>

              <!-- Cards dos serviços -->
              <div v-else class="grid-catalogo">

                <q-card
                  v-for="servico in servicosFiltrados"
                  :key="servico.id"
                  flat
                  bordered
                  class="card-catalogo"
                >
                  <div class="imagem-servico">
                    <q-img
                      v-if="servico.imagem"
                      :src="servico.imagem"
                      :alt="servico.nome"
                      fit="cover"
                      class="imagem-card"
                    />

                    <div v-else class="imagem-padrao">
                      <q-icon name="content_cut" size="42px" />
                    </div>
                  </div>

                  <q-card-section class="conteudo-card">
                    <div class="nome-servico">
                      {{ servico.nome }}
                    </div>

                    <div class="descricao-servico">
                      {{ servico.descricao }}
                    </div>
                  </q-card-section>

                  <!-- Botão de adicionar -->
                  <q-btn
                    round
                    unelevated
                    :icon="servicoJaAdicionado(servico) ? 'check' : 'add'"
                    class="botao-adicionar-servico"
                    aria-label="Adicionar serviço"
                    :disable="servicoJaAdicionado(servico)"
                    @click.stop="abrirModalCatalogo(servico)"
                  />

                </q-card>

                <!-- Card para criar serviço personalizado -->
                <q-card
                  flat
                  bordered
                  class="card-catalogo card-servico-personalizado"
                  clickable
                  @click="abrirModalPersonalizado"
                >
                  <div class="imagem-servico imagem-personalizada">
                    <q-icon name="add_circle_outline" size="42px" />
                  </div>

                  <q-card-section class="conteudo-card">
                    <div class="nome-servico">
                      Adicionar seu próprio serviço
                    </div>

                    <div class="descricao-servico">
                      Cadastre um serviço exclusivo do seu salão.
                    </div>
                  </q-card-section>
                </q-card>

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

    <!-- Modal de cadastro de serviço -->
    <q-dialog v-model="modalServico">
      <q-card class="modal-servico">

        <q-card-section class="row items-center justify-between">
          <div class="titulo-modal">
            {{ tipoCadastro === 'catalogo'
              ? 'Adicionar serviço'
              : 'Cadastrar serviço próprio' }}
          </div>

          <q-btn
            flat
            round
            dense
            icon="close"
            color="grey-7"
            @click="fecharModal"
          />
        </q-card-section>

        <q-separator />

        <q-form @submit.prevent="concluirAdicao">

          <q-card-section class="q-gutter-md">

            <!-- Serviço do catálogo -->
            <template v-if="tipoCadastro === 'catalogo'">
              <div class="servico-selecionado">
                {{ servicoSelecionado?.nome }}
              </div>

              <div class="texto-apoio-modal">
                Informe os valores praticados pelo seu salão.
              </div>
            </template>

            <!-- Serviço personalizado -->
            <template v-else>
              <q-input
                v-model="nomeServico"
                outlined
                dense
                rounded
                label="Nome do serviço"
                placeholder="Ex.: Hidratação profunda"
                :rules="[v => !!v?.trim() || 'Informe o nome do serviço']"
              />

              <q-input
                v-model="descricaoServico"
                outlined
                dense
                rounded
                type="textarea"
                label="Descrição"
                placeholder="Descreva brevemente o serviço..."
                rows="2"
              />
            </template>

            <!-- Duração -->
            <q-input
              v-model.number="duracaoServico"
              outlined
              dense
              rounded
              type="number"
              label="Duração aproximada (minutos)"
              placeholder="Ex.: 30"
              min="1"
              :rules="[
                v => Number.isInteger(Number(v)) && Number(v) > 0
                  || 'Informe uma duração válida'
              ]"
            />

            <!-- Preço -->
            <q-input
              v-model.number="precoServico"
              outlined
              dense
              rounded
              type="number"
              step="0.01"
              min="0"
              prefix="R$"
              label="Valor do serviço"
              placeholder="Ex.: 45,00"
              :rules="[
                v => v !== '' && v !== null && Number.isFinite(Number(v)) && Number(v) >= 0
                  || 'Informe um valor válido'
              ]"
            />

          </q-card-section>

          <q-card-actions align="right" class="acoes-modal">
            <q-btn
              flat
              no-caps
              label="Cancelar"
              class="botao-cancelar"
              @click="fecharModal"
            />

            <q-btn
              unelevated
              no-caps
              type="submit"
              label="Concluir"
              class="botao-concluir"
              :loading="salvandoServico"
              :disable="salvandoServico"
            />
          </q-card-actions>

        </q-form>
      </q-card>
    </q-dialog>

  </q-page>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useQuasar } from 'quasar'
import { keycloak } from '../boot/keycloak.js'

const $q = useQuasar()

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



// Controle do modal de cadastro
const modalServico = ref(false)
const tipoCadastro = ref('catalogo')
const salvandoServico = ref(false)

// Serviço selecionado no catálogo
const servicoSelecionado = ref(null)

// Dados do formulário
const duracaoServico = ref('')
const precoServico = ref('')

// Dados do serviço personalizado
const nomeServico = ref('')
const descricaoServico = ref('')

// Abre o modal para serviço do catálogo
function abrirModalCatalogo(servico) {
  tipoCadastro.value = 'catalogo'
  servicoSelecionado.value = servico

  duracaoServico.value = ''
  precoServico.value = ''

  modalServico.value = true
}

// Abre o modal para serviço personalizado
function abrirModalPersonalizado() {
  tipoCadastro.value = 'personalizado'
  servicoSelecionado.value = null

  nomeServico.value = ''
  descricaoServico.value = ''
  duracaoServico.value = ''
  precoServico.value = ''

  modalServico.value = true
}

// Fecha o modal
function fecharModal() {
  modalServico.value = false
}



async function carregarServicosSalao() {
  carregandoSalao.value = true
  erroSalao.value = ''

  try {
    const cdSalao = localStorage.getItem('cobiar.salaoAtivo')
    if (!cdSalao) {
      throw new Error('Selecione um salão em Meus salões antes de carregar os serviços.')
    }

    // Atualiza o token caso esteja próximo de expirar.
    await keycloak.updateToken(30)

    const resposta = await fetch(
      `http://localhost:8082/api/me/saloes/${encodeURIComponent(cdSalao)}/servicos`,
      {
        method: 'GET',
        headers: {
          Authorization: `Bearer ${keycloak.token}`
        }
      }
    )

    if (!resposta.ok) {
      const erro = await resposta.json().catch(() => ({}))
      throw new Error(erro.detail || erro.message || erro.erro || `Erro HTTP: ${resposta.status}`)
    }

    const dados = await resposta.json()

    servicosSalao.value = dados.map(servico => ({
      id: servico.cdServico ?? servico.id,
      catalogoId: servico.cdCatalogo ?? servico.catalogoId ?? null,
      nome: servico.nmServico ?? servico.nome,
      preco: servico.vlServico ?? servico.preco,
      duracao: servico.duracaoMinutos ?? servico.duracao,
      icone: 'content_cut'
    }))

  } catch (erro) {
    console.error('Erro ao carregar serviços do salão:', erro)
    erroSalao.value = erro.message || 'Não foi possível carregar os serviços do salão.'
  } finally {
    carregandoSalao.value = false
  }
}


// Consulta os serviços cadastrados no catálogo do banco.
async function carregarCatalogo() {
  carregandoCatalogo.value = true
  erroCatalogo.value = ''

  try {
    const resposta = await fetch('http://localhost:8082/api/catalogo')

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

function servicoJaAdicionado(servico) {
  return servicosSalao.value.some(
    item => item.catalogoId === servico.id
  )
}

async function concluirAdicao() {
  if (salvandoServico.value) return
  const personalizado = tipoCadastro.value === 'personalizado'
  salvandoServico.value = true

  try {
    const cdSalao = localStorage.getItem('cobiar.salaoAtivo')
    if (!cdSalao) {
      throw new Error('Selecione um salão em Meus salões antes de cadastrar serviços.')
    }

    await keycloak.updateToken(30)
    const endpoint = personalizado
      ? `http://localhost:8082/api/me/saloes/${encodeURIComponent(cdSalao)}/servicos/personalizados`
      : `http://localhost:8082/api/me/saloes/${encodeURIComponent(cdSalao)}/servicos/catalogo`
    const payload = personalizado
      ? {
          nmServico: nomeServico.value.trim(),
          dsServico: descricaoServico.value.trim(),
          vlServico: Number(precoServico.value),
          duracaoMinutos: Number(duracaoServico.value)
        }
      : {
          cdCatalogo: servicoSelecionado.value.id,
          vlServico: Number(precoServico.value),
          duracaoMinutos: Number(duracaoServico.value)
        }
    const resposta = await fetch(endpoint, {
      method: 'POST',
      headers: {
        Authorization: `Bearer ${keycloak.token}`,
        'Content-Type': 'application/json'
      },
      body: JSON.stringify(payload)
    })

    if (!resposta.ok) {
      const erro = await resposta.json().catch(() => ({}))
      throw new Error(erro.detail || erro.message || `Erro HTTP: ${resposta.status}`)
    }

    const servico = await resposta.json()
    servicosSalao.value.push({
      id: servico.cdServico,
      catalogoId: servico.cdCatalogo ?? null,
      nome: servico.nmServico,
      preco: servico.vlServico,
      duracao: servico.duracaoMinutos,
      icone: 'content_cut'
    })
    fecharModal()
    $q.notify({ type: 'positive', message: 'Serviço adicionado ao salão.' })
  } catch (erro) {
    console.error('Erro ao cadastrar serviço:', erro)
    $q.notify({
      type: 'negative',
      message: erro.message || 'Não foi possível cadastrar o serviço.'
    })
  } finally {
    salvandoServico.value = false
  }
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

/* Botão de adicionar serviço */
.card-catalogo {
  position: relative;
}

.botao-adicionar-servico {
  position: absolute;
  right: 12px;
  bottom: 12px;
  width: 44px;
  height: 44px;
  background-color: #fffdf9;
  color: #a17b42;
  border: 1px solid #e8dfd3;
  opacity: 0;
  transform: scale(0.85);
  transition: opacity 0.2s ease, transform 0.2s ease;
  z-index: 2;
}

.card-catalogo:hover .botao-adicionar-servico {
  opacity: 1;
  transform: scale(1);
}

.botao-adicionar-servico:disabled {
  opacity: 1 !important;
  color: #7d956e;
  background-color: #f3f2e9;
}

/* Card de serviço personalizado */
.imagem-personalizada {
  color: #a17b42;
  background-color: #f2efcf;
}

/* Modal */
.modal-servico {
  width: 100%;
  max-width: 430px;
  background-color: #fffdf9;
  border: 1px solid #e8dfd3;
  border-radius: 18px;
}

.titulo-modal {
  color: #493020;
  font-size: 19px;
  font-weight: 600;
}

.servico-selecionado {
  color: #493020;
  font-size: 17px;
  font-weight: 600;
}

.texto-apoio-modal {
  color: #998b7e;
  font-size: 13px;
}

.acoes-modal {
  padding: 12px 16px 18px;
  gap: 8px;
}

.botao-cancelar {
  color: #81766c;
}

.botao-concluir {
  background-color: #a17b42;
  color: white;
  border-radius: 9px;
  padding: 8px 20px;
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

  /* Dispositivos sem hover */
  @media (hover: none) {
    .botao-adicionar-servico {
      opacity: 1;
      transform: scale(1);
    }
  }
}
</style>
