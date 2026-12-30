
<template>
  <div class="cadastro-page flex flex-center q-pa-md">
    <div class="cadastro-container">

      <!-- Cabeçalho -->
      <div class="text-center q-mb-lg">
        <div class="logo">Cobiar</div>
        <div class="slogan">Conectando beleza e bem-estar</div>
      </div>

      <q-card class="cadastro-card" flat>
        <q-card-section
          v-if="!perfilSelecionado"
          class="text-center q-pb-sm"
        >
          <div class="text-h5 text-weight-bold titulo">
            Crie sua conta
          </div>

          <div class="text-subtitle2 texto-secundario q-mt-sm">
            Faça parte da comunidade Cobiar.
          </div>
        </q-card-section>

        <q-card-section>

          <!-- SELEÇÃO DE PERFIL -->
          <div v-if="!perfilSelecionado">

            <div class="text-subtitle1 text-weight-medium text-center q-mb-md">
              Como deseja se cadastrar?
            </div>

            <div class="row q-col-gutter-md">

              <div class="col-12 col-sm-4">
                <q-card
                  flat
                  bordered
                  class="perfil-card"
                  clickable
                  @click="selecionarPerfil('cliente')"
                >
                  <q-card-section class="text-center">
                    <q-icon name="person" size="42px" class="perfil-icon" />
                    <div class="text-weight-bold q-mt-sm">Cliente</div>
                    <div class="perfil-descricao">
                      Quero agendar serviços.
                    </div>
                  </q-card-section>
                </q-card>
              </div>

              <div class="col-12 col-sm-4">
                <q-card
                  flat
                  bordered
                  class="perfil-card"
                  clickable
                  @click="selecionarPerfil('cabeleireiro')"
                >
                  <q-card-section class="text-center">
                    <q-icon name="content_cut" size="42px" class="perfil-icon" />
                    <div class="text-weight-bold q-mt-sm">Cabeleireiro</div>
                    <div class="perfil-descricao">
                      Quero atender clientes.
                    </div>
                  </q-card-section>
                </q-card>
              </div>

              <div class="col-12 col-sm-4">
                <q-card
                  flat
                  bordered
                  class="perfil-card"
                  clickable
                  @click="selecionarPerfil('administrador')"
                >
                  <q-card-section class="text-center">
                    <q-icon name="store" size="42px" class="perfil-icon" />
                    <div class="text-weight-bold q-mt-sm">Administrador</div>
                    <div class="perfil-descricao">
                      Quero gerenciar meu salão.
                    </div>
                  </q-card-section>
                </q-card>
              </div>

            </div>
          </div>

          <!-- FORMULÁRIOS -->
          <div v-else>

            <!-- TÍTULO DO PERFIL -->
            <div class="row items-center q-mb-lg">
              <q-btn
                flat
                round
                icon="arrow_back"
                color="dark"
                @click="voltarPerfil"
              />

              <div class="col text-center">
                <div class="text-h6 text-weight-bold titulo">
                  {{ tituloPerfil }}
                </div>

                <div class="text-caption texto-secundario">
                  Preencha seus dados para continuar.
                </div>
              </div>

              <div style="width: 40px"></div>
            </div>

            <!-- INDICADOR DAS ETAPAS DO ADMINISTRADOR -->
            <div v-if="perfilSelecionado === 'administrador'" class="q-mb-lg">

              <div class="row justify-between items-center q-mb-sm">
                <span
                  :class="etapa === 1 ? 'etapa-ativa' : 'etapa-inativa'"
                >
                  1. Dados pessoais
                </span>

                <span
                  :class="etapa === 2 ? 'etapa-ativa' : 'etapa-inativa'"
                >
                  2. Dados do salão
                </span>
              </div>

              <q-linear-progress
                :value="etapa === 1 ? 0.5 : 1"
                color="warning"
                track-color="grey-3"
                rounded
                size="7px"
              />

            </div>

            <q-form
              ref="formRef"
              @submit.prevent="avancarOuFinalizar"
            >

              <!-- DADOS PESSOAIS -->
              <div v-if="etapa === 1">

                <div class="campo-titulo">Dados pessoais</div>

                <q-input
                  v-model="form.nome"
                  outlined
                  rounded
                  label="Nome completo *"
                  placeholder="Digite seu nome"
                  class="q-mb-md"
                  :rules="[regraObrigatoria, regraSemNumeros]"
                >
                  <template #prepend>
                    <q-icon name="person_outline" />
                  </template>
                </q-input>

                <q-input
                  v-model="form.email"
                  outlined
                  rounded
                  type="email"
                  label="E-mail *"
                  placeholder="Digite seu e-mail"
                  class="q-mb-md"
                  :rules="[regraObrigatoria, regraEmail]"
                >
                  <template #prepend>
                    <q-icon name="mail_outline" />
                  </template>
                </q-input>

                <q-input
                  v-model="form.senha"
                  outlined
                  rounded
                  :type="mostrarSenha ? 'text' : 'password'"
                  label="Senha *"
                  placeholder="Crie uma senha"
                  class="q-mb-md"
                  :rules="[regraObrigatoria, regraTamanhoSenha]"
                >
                  <template #prepend>
                    <q-icon name="lock_outline" />
                  </template>

                  <template #append>
                    <q-icon
                      :name="mostrarSenha ? 'visibility_off' : 'visibility'"
                      class="cursor-pointer"
                      @click="mostrarSenha = !mostrarSenha"
                    />
                  </template>
                </q-input>

                <q-input
                  v-model="form.confirmarSenha"
                  outlined
                  rounded
                  :type="mostrarConfirmacao ? 'text' : 'password'"
                  label="Confirmar senha *"
                  placeholder="Digite novamente sua senha"
                  class="q-mb-md"
                  :rules="[
                    regraObrigatoria,
                    valor => valor === form.senha || 'As senhas não coincidem.'
                  ]"
                >
                  <template #prepend>
                    <q-icon name="lock_outline" />
                  </template>

                  <template #append>
                    <q-icon
                      :name="mostrarConfirmacao ? 'visibility_off' : 'visibility'"
                      class="cursor-pointer"
                      @click="mostrarConfirmacao = !mostrarConfirmacao"
                    />
                  </template>
                </q-input>

                <!-- CÓDIGO DO SALÃO: CABELEIREIRO -->
                <div v-if="perfilSelecionado === 'cabeleireiro'">

                  <div class="campo-titulo q-mt-lg">
                    Vincular ao salão
                  </div>

                  <q-input
                    v-model="form.codigoSalao"
                    outlined
                    rounded
                    label="Código do salão *"
                    placeholder="Digite o código fornecido pelo administrador"
                    :rules="[regraObrigatoria]"
                  >
                    <template #prepend>
                      <q-icon name="store" />
                    </template>
                  </q-input>

                  <div class="text-caption texto-secundario q-mt-sm">
                    Solicite o código ao administrador do salão.
                  </div>

                </div>

              </div>

              <!-- DADOS DO SALÃO: ADMINISTRADOR -->
              <div v-else-if="
                perfilSelecionado === 'administrador' && etapa === 2
              ">

                <div class="campo-titulo">Informações do salão</div>

                <q-input
                  v-model="form.nomeSalao"
                  outlined
                  rounded
                  label="Nome do salão *"
                  placeholder="Ex.: Studio Beleza"
                  class="q-mb-md"
                  :rules="[regraObrigatoria]"
                >
                  <template #prepend>
                    <q-icon name="store" />
                  </template>
                </q-input>

                <q-separator class="q-my-lg" />

                <div class="campo-titulo">Endereço</div>

                <q-input
                  v-model="form.cep"
                  outlined
                  rounded
                  label="CEP *"
                  mask="#####-###"
                  placeholder="00000-000"
                  class="q-mb-md"
                  :rules="[regraObrigatoria]"
                >
                  <template #prepend>
                    <q-icon name="location_on" />
                  </template>
                </q-input>

                <q-input
                  v-model="form.logradouro"
                  outlined
                  rounded
                  label="Logradouro *"
                  placeholder="Rua, avenida..."
                  class="q-mb-md"
                  :rules="[regraObrigatoria, regraSemNumeros]"
                />

                <div class="row q-col-gutter-md">

                  <div class="col-5">
                    <q-input
                      v-model="form.numero"
                      outlined
                      rounded
                      label="Número *"
                      class="q-mb-md"
                      :rules="[regraObrigatoria]"
                    />
                  </div>

                  <div class="col-7">
                    <q-input
                      v-model="form.complemento"
                      outlined
                      rounded
                      label="Complemento (opcional)"
                      class="q-mb-md"
                    />
                  </div>

                </div>

                <q-input
                  v-model="form.bairro"
                  outlined
                  rounded
                  label="Bairro *"
                  class="q-mb-md"
                  :rules="[regraObrigatoria]"
                />

                <q-input
                  v-model="form.cidade"
                  outlined
                  rounded
                  label="Cidade *"
                  class="q-mb-md"
                  :rules="[regraObrigatoria, regraSemNumeros]"
                />

                <q-select
                  v-model="form.estado"
                  outlined
                  rounded
                  label="Estado *"
                  :options="estados"
                  emit-value
                  map-options
                  class="q-mb-md"
                  :rules="[regraObrigatoria]"
                />

              </div>

              <!-- BOTÕES -->
              <div class="row q-gutter-sm q-mt-lg">

                <q-btn
                  v-if="
                    perfilSelecionado === 'administrador' && etapa === 2
                  "
                  outline
                  color="dark"
                  label="Voltar"
                  class="col action-button"
                  no-caps
                  @click="etapa = 1"
                />

                <q-btn
                  type="submit"
                  color="warning"
                  text-color="dark"
                  unelevated
                  class="col action-button"
                  no-caps
                  :label="
                    perfilSelecionado === 'administrador' && etapa === 1
                      ? 'Continuar'
                      : 'Concluir cadastro'
                  "
                  :icon-right="
                    perfilSelecionado === 'administrador' && etapa === 1
                      ? 'arrow_forward'
                      : 'check'
                  "
                />

              </div>
            </q-form>

          </div>

        </q-card-section>

        <q-separator color="grey-3" />

        <q-card-section class="text-center">
          <div class="texto-secundario">
            Já possui uma conta?
            <q-btn
              flat
              dense
              no-caps
              color="primary"
              label="Entrar"
              @click="entrar"
            />
          </div>
        </q-card-section>

      </q-card>

      <div class="text-center rodape q-mt-lg">
        © 2026 Cobiar. Todos os direitos reservados.
      </div>

    </div>
  </div>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import { useQuasar } from 'quasar'
import { iniciarLogin } from '../boot/keycloak.js'

function entrar() {
  iniciarLogin()
}

const $q = useQuasar()

const formRef = ref(null)

const perfilSelecionado = ref(null)
const etapa = ref(1)

const mostrarSenha = ref(false)
const mostrarConfirmacao = ref(false)

const form = reactive({
  nome: '',
  email: '',
  senha: '',
  confirmarSenha: '',
  codigoSalao: '',

  nomeSalao: '',
  cep: '',
  logradouro: '',
  numero: '',
  complemento: '',
  bairro: '',
  cidade: '',
  estado: ''
})

const estados = [
  { label: 'Acre', value: 'AC' },
  { label: 'Alagoas', value: 'AL' },
  { label: 'Amapá', value: 'AP' },
  { label: 'Amazonas', value: 'AM' },
  { label: 'Bahia', value: 'BA' },
  { label: 'Ceará', value: 'CE' },
  { label: 'Distrito Federal', value: 'DF' },
  { label: 'Espírito Santo', value: 'ES' },
  { label: 'Goiás', value: 'GO' },
  { label: 'Maranhão', value: 'MA' },
  { label: 'Mato Grosso', value: 'MT' },
  { label: 'Mato Grosso do Sul', value: 'MS' },
  { label: 'Minas Gerais', value: 'MG' },
  { label: 'Pará', value: 'PA' },
  { label: 'Paraíba', value: 'PB' },
  { label: 'Paraná', value: 'PR' },
  { label: 'Pernambuco', value: 'PE' },
  { label: 'Piauí', value: 'PI' },
  { label: 'Rio de Janeiro', value: 'RJ' },
  { label: 'Rio Grande do Norte', value: 'RN' },
  { label: 'Rio Grande do Sul', value: 'RS' },
  { label: 'Rondônia', value: 'RO' },
  { label: 'Roraima', value: 'RR' },
  { label: 'Santa Catarina', value: 'SC' },
  { label: 'São Paulo', value: 'SP' },
  { label: 'Sergipe', value: 'SE' },
  { label: 'Tocantins', value: 'TO' }
]

const tituloPerfil = computed(() => {
  const titulos = {
    cliente: 'Cadastro de cliente',
    cabeleireiro: 'Cadastro de cabeleireiro',
    administrador: 'Cadastro de administrador'
  }

  return titulos[perfilSelecionado.value]
})

const regraObrigatoria = valor =>
  (valor !== null && valor !== undefined && String(valor).trim() !== '') ||
  'Este campo é obrigatório.'

const regraEmail = valor =>
  /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(valor) ||
  'Digite um e-mail válido.'

const regraTamanhoSenha = valor =>
  (String(valor || '').length >= 8 && String(valor || '').length <= 128) ||
  'Sua senha precisa ter entre 8 e 128 caracteres.'

const regraSemNumeros = valor =>
  !/[0-9]/.test(String(valor || '')) ||
  'Este campo não pode conter números.'

function selecionarPerfil(perfil) {
  perfilSelecionado.value = perfil
  etapa.value = 1
}

function voltarPerfil() {
  perfilSelecionado.value = null
  etapa.value = 1
}

async function avancarOuFinalizar() {
  const valido = await formRef.value.validate()

  if (!valido) return

  // Primeira etapa do administrador: avançar para os dados do salão.
  if (
    perfilSelecionado.value === 'administrador' &&
    etapa.value === 1
  ) {
    etapa.value = 2
    return
  }

  finalizarCadastro()
}

async function finalizarCadastro() {
  try {
    const response = await fetch('http://localhost:8082/api/cadastro', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        nome: form.nome.trim(),
        email: form.email.trim(),
        senha: form.senha,
        perfil: perfilSelecionado.value,
        codigoSalao: form.codigoSalao.trim(),
        nomeSalao: form.nomeSalao.trim(),
        cep: form.cep.trim(),
        logradouro: form.logradouro.trim(),
        numero: form.numero.trim(),
        complemento: form.complemento.trim(),
        bairro: form.bairro.trim(),
        cidade: form.cidade.trim(),
        estado: form.estado
      })
    })

    const result = await response.json().catch(() => ({}))

    if (!response.ok) {
      throw new Error(
        result.erro || result.detail || result.message || 'Não foi possível concluir o cadastro.'
      )
    }

    $q.notify({
      type: 'positive',
      message: 'Usuário cadastrado com sucesso!',
      position: 'top',
      timeout: 1500
    })
    await new Promise(resolve => window.setTimeout(resolve, 1500))
    await entrar()
  } catch (error) {
    $q.notify({
      type: 'negative',
      message: error.message || 'Não foi possível conectar à API.',
      position: 'top',
      timeout: 6000
    })
  }
}

</script>

<style scoped>
.cadastro-page {
  min-height: 100vh;
  background: #f5f0e6;
  padding-top: 40px;
  padding-bottom: 40px;
}

.cadastro-container {
  width: 100%;
  max-width: 650px;
}

.logo {
  font-size: 38px;
  font-weight: 800;
  letter-spacing: 1px;
  color: #c49a35;
}

.slogan {
  color: #777064;
  font-size: 13px;
  letter-spacing: 0.5px;
}

.cadastro-card {
  width: 100%;
  border-radius: 20px;
  background: #ffffff;
  box-shadow: 0 8px 35px rgba(49, 41, 24, 0.08);
}

.titulo {
  color: #25231f;
}

.texto-secundario {
  color: #817c72;
}

.perfil-card {
  height: 100%;
  border-radius: 14px;
  cursor: pointer;
  transition: all 0.2s ease;
  border-color: #e6e0d5;
}

.perfil-card:hover {
  border-color: #c49a35;
  background: #fffaf0;
  transform: translateY(-3px);
  box-shadow: 0 5px 15px rgba(196, 154, 53, 0.12);
}

.perfil-icon {
  color: #bd9130;
}

.perfil-descricao {
  color: #817c72;
  font-size: 11px;
  margin-top: 5px;
}

.campo-titulo {
  color: #33302a;
  font-weight: 700;
  font-size: 15px;
  margin-bottom: 14px;
}

.etapa-ativa {
  color: #a47b20;
  font-size: 12px;
  font-weight: 700;
}

.etapa-inativa {
  color: #aaa49a;
  font-size: 12px;
}

.rodape {
  color: #999184;
  font-size: 12px;
}

@media (max-width: 599px) {
  .cadastro-page {
    padding: 20px 12px;
  }

  .cadastro-card {
    border-radius: 16px;
  }

  .logo {
    font-size: 32px;
  }

  .perfil-descricao {
    font-size: 12px;
  }
}
</style>
