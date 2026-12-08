# 💱 Cotação Inteligente
 
> Aplicativo Android de cotações de moedas fiduciárias e criptomoedas, com **análise de mercado gerada por Inteligência Artificial (Google Gemini)** a partir do histórico salvo localmente no dispositivo.
 
![Kotlin](https://img.shields.io/badge/Kotlin-2.1.20-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![Hilt](https://img.shields.io/badge/DI-Hilt%202.60.1-34A853)
![Room](https://img.shields.io/badge/Room-3.0.3-3DDC84?logo=android&logoColor=white)
![Gemini](https://img.shields.io/badge/IA-Google%20Gemini-8E75B2?logo=googlegemini&logoColor=white)
![minSdk](https://img.shields.io/badge/minSdk-24-green)
 
---
 
## 📱 Telas
 
| Splash | Cotações | Gerando análise | Relatório da IA |
|:---:|:---:|:---:|:---:|
| <img width="1080" height="2424" alt="splashscreen" src="https://github.com/user-attachments/assets/16192307-3d43-417a-8c95-0f1770cec04f" /> | <img width="1080" height="2424" alt="home" src="https://github.com/user-attachments/assets/7003c057-d969-4cef-9104-5f0110526d11" /> | <img width="1080" height="2424" alt="carregando tela analise" src="https://github.com/user-attachments/assets/9565175b-e434-4e81-95c9-2fcc60ef62c2" /> | <img width="1080" height="2424" alt="analise" src="https://github.com/user-attachments/assets/a3694d1a-4190-4506-a6a1-b7e3a31f778c" /> |
 
1. **Splash** – apresentação do app por 2,5 s antes de navegar para a Home.
2. **Home** – lista de cotações com filtro por moeda base (**BRL**, **USD**, **EUR**). Cada consulta é persistida no banco local.
3. **Análise (loading)** – o histórico salvo é enviado ao Gemini; a tela mostra o estado `Loading`.
4. **Análise (resultado)** – relatório em português com resumo, tendências e recomendações.
 
---
 
## ✨ Funcionalidades
 
- Consulta de cotações em tempo real pela [Frankfurter API](https://frankfurter.dev) (`/v2/rates?base=`).
- Filtro pela moeda base: Real, Dólar ou Euro.
- **Armazenamento local** de cada consulta com Room, formando um histórico de cotações.
- **Relatório de mercado gerado por IA** (Gemini) a partir desse histórico.
- Interface 100% declarativa com Jetpack Compose e Material 3.
 
---
 
## 🏛️ Arquitetura
 
O projeto segue os princípios da **Clean Architecture** combinados com o padrão **MVVM**, organizados em camadas com responsabilidades bem definidas:
 
```
br.com.devmobileaj.cotacaointeligente
├── presentation/          # Camada de UI
│   ├── view/              # Telas Compose (SplashScreen, Home, Analise, MainActivity)
│   ├── components/        # Componentes reutilizáveis (ItemCurrency)
│   ├── viewmodel/         # RateViewModel, AnaliseViewModel
│   ├── uistate/           # UiStateAnalise (Loading / OnSuccess / OnError)
│   ├── navigation/        # NavHost e rotas (SetupNavigation, StateScreen)
│   └── ui/theme/          # Cores, tipografia e tema
├── domain/                # Regras de negócio (independente de framework de rede)
│   ├── Moeda.kt           # Modelo de domínio (também entidade Room)
│   ├── repository/        # Contrato RateRepository
│   └── usecase/           # RateUseCase
├── data/                  # Implementações de acesso a dados
│   ├── remote/            # ServiceApiFrankfurter (Retrofit)
│   ├── model/             # DTO Rate + mapper toMoeda()
│   ├── local/             # Database e CurrencyDao (Room)
│   └── repository/        # RateRepositoryImpl, CurrencyRepositoryImpl
└── di/                    # App (@HiltAndroidApp), ModuleRate, ModuleCurrency
```
 
### Visão geral das camadas
 
```mermaid
flowchart TB
    subgraph Presentation
        UI[Compose Screens<br/>Home · Analise · Splash]
        RVM[RateViewModel]
        AVM[AnaliseViewModel]
    end
 
    subgraph Domain
        UC[RateUseCase]
        RR[[RateRepository<br/>interface]]
        M[Moeda]
    end
 
    subgraph Data
        RRI[RateRepositoryImpl]
        CRI[CurrencyRepositoryImpl]
        API[ServiceApiFrankfurter<br/>Retrofit]
        DAO[CurrencyDao<br/>Room]
    end
 
    EXT1[(Frankfurter API)]
    EXT2[(currency.db)]
    EXT3[[Google Gemini]]
 
    UI --> RVM & AVM
    RVM --> UC --> RR
    RRI -. implementa .-> RR
    RRI --> API --> EXT1
    RVM --> CRI
    AVM --> CRI --> DAO --> EXT2
    AVM --> EXT3
```
 
### Fluxo de dados
 
**1. Cotações (Home)**
 
```mermaid
sequenceDiagram
    participant H as Home (Compose)
    participant VM as RateViewModel
    participant UC as RateUseCase
    participant R as RateRepositoryImpl
    participant API as Frankfurter API
    participant DB as Room (CurrencyRepositoryImpl)
 
    H->>VM: getRates("BRL" | "USD" | "EUR")
    VM->>UC: invoke(base)
    UC->>R: getRates(base)
    R->>API: GET /v2/rates?base=...
    API-->>R: List<Rate>
    R-->>UC: List<Moeda> (via toMoeda())
    UC-->>VM: List<Moeda>
    VM->>VM: _state.value = lista (StateFlow)
    VM->>DB: salvar(lista)
    VM-->>H: collectAsState() recompõe a lista
```
 
- A troca do filtro altera `stateCurrency`, que dispara um `LaunchedEffect(stateCurrency)` e uma nova consulta.
- O DTO `Rate` (`date`, `base`, `quote`, `rate`) é convertido para o modelo de domínio `Moeda` pela extensão `Rate.toMoeda()`, isolando a UI do formato da API.
- O `RateViewModel` expõe um `StateFlow<List<Moeda>>` — a UI apenas observa o estado, sem conhecer a origem dos dados.
 
**2. Análise com IA** — detalhada na seção [🤖 Implementação de IA](#-implementação-de-ia).
 
### Navegação
 
A navegação é feita com **Navigation Compose**, com rotas centralizadas em `StateScreen`:
 
| Rota | Tela | Observação |
|---|---|---|
| `splash_screen` | `SplashScreen` | Destino inicial; navega para `home` após 2,5 s |
| `home` | `Home` | Lista de cotações + FAB **Analisar** |
| `analise` | `Analise` | Relatório da IA; botão voltar usa `popBackStack()` |
 
---
 
## 💉 Injeção de Dependência (Hilt)
 
Toda a construção de objetos é delegada ao **Dagger Hilt**, o que desacopla as camadas e facilita testes e substituições de implementação.
 
### Pontos de entrada
 
| Classe | Anotação | Papel |
|---|---|---|
| `App` | `@HiltAndroidApp` | Inicializa o grafo de dependências da aplicação (registrado no `AndroidManifest`) |
| `MainActivity` | `@AndroidEntryPoint` | Permite injetar dependências na Activity e nos Composables |
| `RateViewModel` / `AnaliseViewModel` | `@HiltViewModel` + `@Inject constructor` | ViewModels recebem repositórios e casos de uso pelo construtor |
 
Nos Composables, os ViewModels são obtidos com `hiltViewModel()` (`androidx.hilt:hilt-navigation-compose`), que respeita o ciclo de vida de cada destino de navegação.
 
### Módulos
 
Os dois módulos são instalados no `SingletonComponent`, ou seja, ficam disponíveis durante todo o ciclo de vida da aplicação.
 
**`ModuleRate`** – camada remota e domínio de cotações
 
```kotlin
@InstallIn(SingletonComponent::class)
@Module
object ModuleRate {
    @Provides fun provideRetrofit() = Retrofit.Builder()
        .baseUrl(Constante.BASE_URL)                 // https://api.frankfurter.dev/v2/
        .addConverterFactory(GsonConverterFactory.create())
        .build()
 
    @Provides fun provideServiceApi(retrofit: Retrofit) =
        retrofit.create(ServiceApiFrankfurter::class.java)
 
    @Provides fun provideRepositoryRate(service: ServiceApiFrankfurter) = RateRepositoryImpl(service)
 
    @Provides fun provideUseCaseRate(repository: RateRepositoryImpl) = RateUseCase(repository)
}
```
 
**`ModuleCurrency`** – persistência local
 
```kotlin
@InstallIn(SingletonComponent::class)
@Module
object ModuleCurrency {
    @Provides fun provideDatabase(@ApplicationContext context: Context): Database =
        Room.databaseBuilder(context, Database::class.java, "currency.db").build()
 
    @Provides fun provideCurrencyDao(database: Database): CurrencyDao = database.currencyDao()
 
    @Provides fun provideCurrencyRepository(currencyDao: CurrencyDao) = CurrencyRepositoryImpl(currencyDao)
}
```
 
### Grafo de dependências
 
```mermaid
flowchart LR
    Retrofit --> ServiceApiFrankfurter --> RateRepositoryImpl --> RateUseCase --> RateViewModel
    Context["@ApplicationContext"] --> Database --> CurrencyDao --> CurrencyRepositoryImpl
    CurrencyRepositoryImpl --> RateViewModel
    CurrencyRepositoryImpl --> AnaliseViewModel
```
 
Repare que o `RateUseCase` depende da **abstração** `RateRepository` (camada de domínio), enquanto o módulo fornece a implementação concreta `RateRepositoryImpl` — aplicação direta do **Princípio da Inversão de Dependência**.
 
---
 
## 💾 Armazenamento Local (Room)
 
O app utiliza **Room 3** (`androidx.room3`, versão 3.0.3) com processamento de anotações via **KSP** para guardar o histórico de cotações. É esse histórico que alimenta a análise da IA.
 
### Entidade
 
```kotlin
@Entity(tableName = "currency")
data class Moeda(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val data: String,     // data da cotação
    val simbolo: String,  // moeda base   (ex.: USD)
    val cotacao: String,  // moeda cotada (ex.: AED)
    val valor: Double,    // taxa de câmbio
)
```
 
### DAO
 
```kotlin
@Dao
interface CurrencyDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun salvar(currency: List<Moeda>)
 
    @Query("SELECT * FROM currency ORDER BY data DESC")
    suspend fun getCurrencies(): List<Moeda>
}
```
 
### Banco
 
```kotlin
@Database(entities = [Moeda::class], version = 1)
abstract class Database : RoomDatabase() {
    abstract fun currencyDao(): CurrencyDao
}
```
 
**Como funciona:**
 
- Sempre que o `RateViewModel` recebe uma lista não vazia da API, ele chama `CurrencyRepositoryImpl.salvar(lista)`, gravando as cotações em `currency.db`.
- O `AnaliseViewModel` lê o histórico com `getCurrencies()` (mais recentes primeiro) para montar o prompt da IA.
- Todas as operações são `suspend` e executadas em `viewModelScope`, sem bloquear a thread principal.
- O `CurrencyRepositoryImpl` encapsula o DAO, de modo que os ViewModels não dependem diretamente do Room.
 
---
 
## 🤖 Implementação de IA
 
A tela **Resultado da Análise** usa o **Google Gemini** através do SDK `com.google.ai.client.generativeai` para transformar o histórico local de cotações em um relatório de mercado legível.
 
### Configuração do modelo
 
```kotlin
private val generativeModel by lazy {
    GenerativeModel(
        modelName = "gemini-3.5-flash-lite",
        apiKey = BuildConfig.GEMINI_API_KEY
    )
}
```
 
- O modelo é criado de forma **preguiçosa** (`by lazy`), apenas quando a análise é solicitada.
- A **chave da API não fica no código-fonte**: ela é lida do `local.properties` (ignorado pelo Git) no `build.gradle.kts` e exposta via `BuildConfig`:
 
```kotlin
val geminiapikey = localProperties.getProperty("GEMINI_API_KEY") ?: ""
buildConfigField("String", "GEMINI_API_KEY", "\"$geminiapikey\"")
```
 
### Pipeline da análise
 
```mermaid
flowchart LR
    A[Abrir tela Análise] --> B[AnaliseViewModel.init]
    B --> C[UiState = Loading]
    C --> D[Room: getCurrencies]
    D -->|lista vazia| E[OnError: Nenhum valor encontrado]
    D -->|com dados| F[Amostra de até 100 registros]
    F --> G[Monta prompt estruturado]
    G --> H[Gemini: generateContent]
    H -->|sucesso| I[OnSuccess relatório]
    H -->|exceção| J[OnError mensagem]
```
 
1. **Coleta** – o histórico é lido do Room; se estiver vazio, o usuário é orientado com uma mensagem de erro.
2. **Amostragem** – são usados no máximo **100 registros**, limitando o tamanho do prompt (custo e latência). Cada registro é serializado em uma linha:
```
moeda = USD | cotacao = AED | valor = 3.67 | data = 2026-12-08
```
3. **Engenharia de prompt** – o prompt define um papel, fornece o contexto e impõe a estrutura da resposta:
```text
Você é um especialista em análise de mercados financeiros e moedas.
Analise o histórico de cotações abaixo salvo no banco de dados do aplicativo
e gere um relatório claro e objetivo sobre tendências de mercado.
 
Histórico de Cotações:
<amostra de dados>
 
Estrutura do Relatório:
1. Resumo do Comportamento das Moedas.
2. Tendências Identificadas.
3. Recomendações em tópicos curtos.
 
Responda em português do Brasil com boa formatação.
```
4. **Geração** – `generativeModel.generateContent(prompt)` é chamado dentro de `viewModelScope.launch`, de forma assíncrona.
5. **Estado da UI** – o resultado é publicado em um `StateFlow<UiStateAnalise>`:
 
```kotlin
open class UiStateAnalise {
    object Loading : UiStateAnalise()
    data class OnSuccess(val relatorio: String) : UiStateAnalise()
    data class OnError(val mensage: String) : UiStateAnalise()
}
```
 
A tela `Analise` reage a cada estado com um `when`: `CircularProgressIndicator` + “Gerando relatório com IA...” no carregamento, o texto do relatório (com rolagem vertical) no sucesso e a mensagem de erro em caso de falha.
 
> ⚠️ O relatório é gerado por IA e tem caráter **informativo**. Não constitui recomendação de investimento — por isso a própria tela orienta: *“Verifique as análises e tire suas próprias conclusões.”*
 
---
 
## 🛠️ Tecnologias
 
| Categoria | Biblioteca / Ferramenta | Versão |
|---|---|---|
| Linguagem | Kotlin | 2.1.20 |
| Build | Android Gradle Plugin | 9.4.1 |
| UI | Jetpack Compose (BOM) + Material 3 + Material Icons Extended | 2026.02.01 |
| Navegação | Navigation Compose | 2.10.2 |
| DI | Dagger Hilt + Hilt Navigation Compose | 2.60.1 / 1.4.0 |
| Processamento de anotações | KSP | 2.3.14 |
| Rede | Retrofit + Converter Gson | 3.0.0 |
| Persistência | Room 3 | 3.0.3 |
| IA | Google AI Client SDK (Gemini) | 0.9.0 |
| Assíncrono | Kotlin Coroutines + StateFlow | — |
| SDK Android | minSdk 24 · targetSdk/compileSdk 37 · Java 11 | — |
 
---
 
## 🚀 Como executar
 
### Pré-requisitos
 
- Android Studio atualizado (compatível com AGP 9.4)
- JDK 11+
- Uma chave de API do Gemini, gerada no [Google AI Studio](https://aistudio.google.com/apikey)
 
### Passos
 
```bash
# 1. Clone o repositório
git clone https://github.com/antoniojose2023/CotacaoInteligente.git
cd CotacaoInteligente
```
 
2. Na raiz do projeto, crie (ou edite) o arquivo `local.properties` e adicione a chave:
 
```properties
GEMINI_API_KEY=sua_chave_aqui
```
 
3. Abra o projeto no Android Studio, sincronize o Gradle e execute em um emulador ou dispositivo (Android 7.0+).
 
> 💡 Para que a análise tenha dados, navegue pela Home e alterne os filtros BRL/USD/EUR antes de tocar em **Analisar** — cada consulta alimenta o histórico local.
 
---
 
## 🗺️ Próximos passos
 
- [ ] Renderizar o relatório em **Markdown** (hoje os marcadores `#` e `**` aparecem como texto puro).
- [ ] Evitar duplicidade no histórico: com `id` autogerado, o `REPLACE` não impede registros repetidos — uma chave composta (`data` + `simbolo` + `cotacao`) resolveria.
- [ ] Selecionar os **100 registros mais recentes** (`take(100)` em vez de `takeLast(100)`, já que a consulta é `ORDER BY data DESC`).
- [ ] Anotar os provedores do Hilt com `@Singleton` (Retrofit e Database) para reutilizar as mesmas instâncias.
- [ ] Usar `@Binds` para ligar `RateRepository` → `RateRepositoryImpl` e injetar a abstração também no caso de uso.
- [ ] Migrar para o **Firebase AI Logic**, aproveitando o `google-services` já configurado e evitando a chave da API embarcada no APK.
- [ ] Tratar estados de carregamento e erro também na Home.
- [ ] Testes unitários para ViewModels, caso de uso e repositórios.
 
---
 
## 👨‍💻 Autor
 
**Antonio José** — [@antoniojose2023](https://github.com/antoniojose2023)
 
