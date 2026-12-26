### cobiar

### Processo de autenticação

## Como funciona o cadastro do Cobiar:
O Cobiar, como plataforma de agendamentos, demanda do usuário um login para permiti-lo acessar. Como se fez necessário um processo de autenticação, optei por implementar o Keycloak que facilita a segurança, armazenamento e autorização de logins.
Resumidamente, de forma branda, um processo de autentiação precisa dos seguintes elementos:
* Saber se a pessoa esta autenticada, se estiver encaminha para os serviços que ela pode acessar, se não estiver, encaminha para a seção de login;
* No login, o usuário digita as credenciais, se elas estiverem corretas, um token de acesso deve ser emitido por algum sistema que emita tokens de segurança. No nosso caso, estamos usando o Keycloak que é uma das melhores opções atualmente. Sem o keycloak, o processo de emissão de token precisaria ser desenvolvido manualmente, o que não vale a pena, tendo em vista que linguagens como Java, JavaScript e Python já possuem bibliotecas que ajudam a integrar o Keycloak.
* O token emitido é passado para o frontend que começa usar nas requisições que a API fizer ao backend. Esse token é como uma identificação que carrega apenas informações úteis do usuário para a APi. Por exemplo, no Cobiar existem três áreas: Cliente, Cabeleireiro e administrador. Cada usuário é classificado por uma role (do inglês: função), assim se um usuário tiver a role "cliente" no token, não faz sentido nenhum que ele consiga acessar a área do administrador, por isso toda vez que o usuário se movimenta no sistema, a API está usando o token que o frontend passou para perguntar ao backend: "Esse fulano pode acessar isso aqui?", se ele puder, ótimo, o backend libera, caso contrário, bloqueia.

Esses 3 pontos que citei ocorrem no login do Cobiar através do keycloak e caso queira implementar em seu sistema, não é tão difícil, basta um pouco de pesquisa.

Agora uma parte que me exigiu colocar meus neurônios para trabalhar um pouco mais foi no desenvolvimento da opção de cadastrar um novo usuário. A autenticação em si não é difícil, mas o processo de permitir que os usuários criem novos cadastros é mais complicado. 
Vamos antes contextualizar algumas coisas: O Keycloak armazena dados referentes ao login, como senha (que preferencialmente não deve ser armazenada no banco de dados), userame, email... já o banco armazena dados pessoais, como nome, telefone, endereço... não são dados precisamos necessariamente na hora do login.

Como temos dados de uma mesma entidade em dois lugares diferentes, Keycloak e banco de dados, precisamos relacioná-los de alguma maneira. Meu banco possui três tabelas conforme as roles anteriormente citadas, cliente, cabeleireiro e administrador. Cada uma delas tem uma variável chamada "id_keycloak", onde esse id é equivalente ao id de determinado usuário exibido quando acessamos no Keycloak Users > {nome_do_usuário} > details. Esse id é coletado e posteriormente colocado no banco e dados.
Sobre o processo de criação de um usuário, quando o frontend recebe os dados e passa para a o backend, a API que vai se comunicar com o Keycloak para criar o usuário precisa estar autenticada! Não é apenas o usuário que se autentica, meus queridos, a API também, ela não é tão especial assim.
Brincadeiras a parte, quando criamos os clients do sistema no Keycloak, fazemos um para o frontend, que será responsável por fazer o redirecionamento quando autorizado (a parte que cuida da autenticação do usuário), e um para a API. O Client da API possui um Client Secret localizado em Clients > Credentials  no Keycloak, esse dado precisaser disponibilizado se alguma maneira no backend, de preferência em um arquivo .env que contenha variáveis do sistema, pois como ele é uma informação sigilosa, não deve estar no código e nem ser exposto, muito menos ser oferecido ao navegador. Como esse projeto serve apenas como um processo de aprendizagem, se em determinado momento vocês se depararem com o client secret da minha API, não se apavorem e nem se vangloriem! afinal é apenas um teste, mas isso é realmente muito importante de ter em mente.
Outro fator relevante a ser destacado é que além de oferece um client secret, se a sua API vai criar usuários, ela precisa ter as roles `manage-users` (cria o usuário) e `view-realm`(permite à API obter as roles) na seção Clients > {client_da_api} > Service Account Roles. Basta atribuir as Clients Roles com esses nomes.
Essas duas roles que citei são administrativas e do próprio Keycloak, ou seja, são diferente das que eu criei para clientes, cabeleireiros e administradores de salão.

# O porquê de eu ter quebrado a cabeça com o processo de permitir à API criar usuários no Keycloak:
Eu fiquei horas e horas por três dias tentando resolver esse problema. A API recebia o token e aparentemente estava tudo certo para que ela criasse o usuário, mas estava recebendo `401 Unauthorized`. Eu já não sabia mais como resolver, estava começando a questionar minhas capacidades tecnológicas, foi quando eu parei e falei "Codex... faça o que você quiser, só me ajuda a resolver isso ou eu vou surtar".
Depois de exatos 25 minutos trabalhando, revisando e testando infinitas vezes, o Codex me trouxe a solução e, acreditem ou não, era algo muito simples. Reservei esse trecho para falar sobre esse problema porque talvez alguém pode acabar se deparando com esse erro e ficar completamente perdido e desanimado, então se for de ajuda, gostaria de compartilhar.
O problema era que a versão mais recente do Keycloak, a que eu estava usando(26.8), para que uma API fosse autorizada, ela precisava ter duas informações no token: 
* Audiência: “para qual serviço este token foi emitido?”
* Role/permissão: “o que este token pode fazer nesse serviço?”
O token que estavamos recebendo não possuia a audiência da Admin API, pois em Client Scopes não havia `kc-admin-api`, a responsável por fazer o token possuir uma audiência. Por isso era necessário adicionar e marcá-la como Default (padrão).

Além disso, como a API dependia das roles para criar o usuário, ela precisava ter a Client Role  `view-realm` para obter as roles.
