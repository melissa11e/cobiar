Eu quero implementar um função.
Os administradores pela regra podem ter mais de um salão, entãoimplementei um botão que permite adicionar mais salões ao perfil na página inicial do administrador, ou seja, no arquivo PaginaInicialAdm.vue.

tem algumas coisas que preciso que você faça:
- permitir no backend e com a API o cadastro de um novo salão associado ao cd_administrador daquel usuário ativo.
O formulário que fiz pede, assim como no cadastro, as informações:
nmSalao, cep, logradouro, numero, complemento, bairrO, cidade, estado
aí deve pegar o cd_administrador do usuário ativo e adicionar no bando.
Preciso que você faça essa parte de conectar esse formulário ao banco através da API e registrar lá.

Dito isso, também preciso que o botão "Meus salões" seja funcional. quando clicar nele, ele exibe o nm_salao que está ativo. Quando uma administrador criar uma conta do 0, só haverá um salão, que foi inserido no cadastro. Ali deve mostrar o nm_salao, como disse.
No arquivo PaginaInicialAdm, tem esses dados que são fictícios e devem ser substituídos pelo do banco:
const saloes = ref([
  {
    cdSalao: 'ABC1234567',
    nmSalao: 'Meu primeiro salão'
  }
])
o cdSalao deve ser cd_salao daquele salão e o nmSalão o nm_salao do banco.

é Claro que depois o administrador pode adicionar novos salões, e aí cada card dentro desse botão será um salão com seu nome e código.
Então e no banco tiver 5 salões associados àquele administrador, deve aparecer ali e quando eu clicar em cada um, deve aparecer informações sobre aquele salão, não mudar de página, mas a página ser dinâmica e mostrar as informações sobre aquele salão.
Comos os dados do Dashboard são fixos e ainda não resolvi isso, vamos deixar essa mudança apenas no botão "meus salões", onde ele exibe os salões que tem.

Não mexa em nada do fluxo que já tenho. Não altere nada que não tenha a ver com essa necessidade q estou pedindo, não mexa no visual, faça apenas o que precisa ser feito sem estragar o que já foi feito.
Por fim, registre suas mudanças em um arquivo .md