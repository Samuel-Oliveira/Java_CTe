# Notas de versão

## v4.00.17 - 23/12/2026

### Assinatura: certificado trocado entre empresas

- Em assinaturas simultâneas com certificados diferentes, o XML de uma empresa podia sair assinado com a chave ou o certificado de outra. O `Assinar` guardava os dois em campos estáticos; agora são locais a cada chamada. A API pública e o XML não mudam. É a mesma correção da java-nfe 4.3.4.
- Vale para tudo o que a biblioteca assina: CT-e, CT-e OS, CT-e Simplificado e eventos. Merece atenção a segunda assinatura feita por `CancelamentoUtil.criaProcEventoCancelamento` e `CartaCorrecaoUtil`, que só monta o XML guardado pelo emissor: a SEFAZ não a recebe, então um certificado trocado ali não gerava rejeição.
- A conexão com a SEFAZ é outro ponto: ver a seção seguinte.
- `ConfiguracoesCte.criarConfiguracoes` podia derrubar com `NullPointerException` uma assinatura em andamento em outra thread (Java 8 a 11): deixava nulo, por um instante, o charset padrão do processo. Agora grava UTF-8 direto (`ConfiguracoesCteTest`).
- O XML assinado é lido sempre em UTF-8, sem depender do charset da máquina. No Java 12 ao 17 no Windows, os acentos podiam sair trocados sem `-Dfile.encoding=UTF-8`.
- Novo `AssinarConcorrenteTest`, com dois certificados autoassinados e fictícios (`src/test/resources/assinar-empresa-*.pfx`).

### Conexão com a SEFAZ: certificado SSL por empresa

- Os serviços passam a respeitar o modo multithreading do `Certificado` (`certificado.setModoMultithreading(true)`), como na java-nfe: cada chamada se conecta com o certificado da própria configuração, sem usar nem trocar o do processo. Vale para status, consulta, distribuição de DF-e, envio de CT-e, CT-e OS e CT-e Simplificado e todos os eventos. Antes o modo era ignorado: a conexão saía com o último certificado registrado no processo, ou sem nenhum.
- **Quem emite para mais de uma empresa no mesmo processo precisa ligar o modo.** Sem ele, que continua sendo o padrão, a conexão não muda: o certificado do SSL vale para o processo inteiro, e envios simultâneos podem se conectar com o de outra empresa.
- `CancelamentoUtil.criaProcEventoCancelamento` e `CartaCorrecaoUtil.criaProcEventoCCe`, que só montam XML, deixam de registrar o certificado SSL no processo. Continuam recusando certificado vencido.
- Novo `CertificadoConexaoTest`: servidor HTTPS local que exige o certificado do cliente e confere qual empresa se conectou em cada serviço, sem acesso à SEFAZ.

### Schemas PL_CTe_400 NT 2026.005 RTC SN v1.01 (SVRS, 02/12/2026)

A pasta `schemas/` passa para o pacote da NT 2026.005 RTC SN v1.01, que já traz o da NT 2026.004 RTC v1.02. As duas entraram em produção em 14/12/2026, exceto o evento 412140 (Tributação do SN), que a NT ainda marca como implementação futura. Mudaram `cteModalDutoviario_v4.00.xsd`, `cteTiposBasico_v4.00.xsd` e `evTributacaoSN_v1.00.xsd`, e entrou `evEstornoApropCredPres_v4.00.xsd`; os demais arquivos do pacote vieram iguais. O `schemas.zip` foi regerado.

- **QUEBRA DE COMPILAÇÃO** (vinda do Schema): a raiz do evento 412140 passou de `evTributacaoSN` para `evTribSN`, então a classe `EvTributacaoSN` agora é `EvTribSN`, com os mesmos campos, e o método do `ObjectFactory` é `createEvTribSN()`. O evento é gerado pela Administração Tributária: só afeta quem lê o XML dele. O arquivo continua `evTributacaoSN_v1.00.xsd`.
- Novo evento de Estorno da Apropriação de Crédito Presumido (211111), do tomador, para estornar valores de um evento 211110 autorizado. Vai sempre para a SVRS, inclusive em contingência SVC: classe `EvEstornoApropCredPres`, `Cte.estornoApropriacaoCreditoPresumido(config, evento, valida)`, `ServicosEnum` e `EventosEnum.ESTORNO_APROPRIACAO_CREDITO_PRESUMIDO`.
- Modal dutoviário: nova tag opcional `dRefPgto` (data de referência do pagamento), `Duto.getDRefPgto()` / `setDRefPgto(String)`.
- E-mail (`TEmail`) com padrão mais rígido: não aceita espaço nem um segundo `@`, e o domínio precisa de um ponto seguido de ao menos 2 caracteres. Com a validação ligada, a biblioteca passa a recusar antes do envio e-mails que o schema anterior aceitava, como `a@b.c`.
- Só regras de validação da SEFAZ, sem mudança de leiaute: o CT-e Globalizado (`indGlobalizado`) passa a ser rejeitado (1085); o `vRec` pode ir até o `vTotDFe` (531); e, em 2027 e 2028, com o grupo de compras governamentais, as alíquotas passam a se concentrar no ente comprador: IBS mais CBS na União, só o IBS (UF mais município) no Estado ou no Município (316, 321 e 326).
- Testes: `SchemasCteTest` cobre os eventos 211111 e 412140 e o `dRefPgto`; `WebServiceCteUtilTest`, a URL do 211111.

### Correções

- `EventosEnum.EPEC` tinha o código `110140`, que é o EPEC da NF-e; agora é `110113`, o do CT-e. `EventosEnum.EPEC` e `Cte.epecCte` ficam `@Deprecated`, porque a SEFAZ deixou de aceitar o evento EPEC (NT 2026.004, rejeição 629).
- DACTE de CT-e em Contingência Offline (`tpEmis=2`) sem protocolo não sai mais com a marca "SEM VALOR FISCAL": como no EPEC, ele é impresso antes da autorização. Novo `DacteDTO.isContingenciaOffline()`.
- QR Code do CT-e: o parâmetro `sign` passa a ir também no EPEC (`tpEmis=4`), e não só na Contingência Offline (`tpEmis=2`), como pedem as regras G215/G217 da NT 2026.004. Com `tpEmis=4`, o `criaQRCode` passa a exigir o certificado na configuração.
- Eventos com `valida=true`: além do envelope (`eventoCTe_v4.00.xsd`, que aceita qualquer conteúdo em `detEvento`), o conteúdo do `detEvento` passa a ser validado no XSD do próprio evento (`evCancCTe`, `evCCeCTe`, `evApropriaCredPres`...). A pasta de schemas precisa ter o XSD do evento enviado; senão, a validação lança `CteException` ("Schema Cte não Localizado"). A conferência pega tanto a estrutura (campo faltando, fora de ordem ou de outro evento) quanto valores fora do schema (enumeração, padrão, tamanho ou tipo).
- `IbsCbsUtil`: um `cClassTrib` inexistente ou vazio não herda mais o CST, a classificação nem a tributação regular da prestação anterior, e uma classificação sem `cClassTrib` no JSON não causa mais `NullPointerException`. Use uma instância por documento: os totais acumulam.

## v4.00.16 - 28/11/2026

### Schemas PL_CTe_400 NT 2026.005 RTC SN v1.00 (republicado em 11/11/2026)

A pasta `schemas/` passa do pacote da NT 2026.002 RTC v1.01 para o da NT 2026.005 RTC SN v1.00, que já traz tudo o que a NT 2026.004 RTC v1.01 trouxe. Mudaram `cteTiposBasico_v4.00.xsd` e `DFeTiposBasicos_v1.00.xsd`, e entraram `evApropriaCredPres_v4.00.xsd`, `evTributacaoSN_v1.00.xsd` e `evCancTributacaoSN_v1.00.xsd`. O `schemas.zip` foi regerado.

#### ⚠️ Breaking Change: IBS/CBS do CT-e Simplificado por item

A NT 2026.004 tirou o grupo `IBSCBS` do `imp` do CT-e Simplificado e o levou para cada item (`det`), para que cada prestação tenha a própria tributação e o CT-e Simplificado volte a aceitar destinos diferentes (a regra G101a, rejeição 370, foi revogada). Os totais vão para o novo `total/IBSCBSTot`.

| Classe | Antes | Depois |
|---|---|---|
| `TCTeSimp.InfCte.Imp` | `getIBSCBS()` / `setIBSCBS(TTribCTe)` | removido |
| `TCTeSimp.InfCte.Det` | | `getIBSCBS()` / `setIBSCBS(TTribCTe)` |
| `TCTeSimp.InfCte.Total` | | `getIBSCBSTot()` / `setIBSCBSTot(TIBSCBSTot)` |

```java
// ANTES
imp.setIBSCBS(tribCTe);

// DEPOIS: um grupo por item e o total no grupo total
det.setIBSCBS(tribCTeDoItem);
total.setIBSCBSTot(ibsCbsUtil.preencheTotaisIbsCbs());
```

#### NT 2026.004 RTC v1.01 (Valor Líquido)

- Valor líquido da prestação, sem tributos: `vTPrestLiq` em `vPrest` do CT-e e do CT-e OS; `vPrestLiq` em cada `det` e `vTPrestLiq` no `total` do CT-e Simplificado.
- Grupo `gICMSPrevistoPagtoAntecip` (`vICMSPrevisto`) no ICMS de `TImp` e `TImpOS`, para o pagamento antecipado e a compra governamental com fornecimento posterior (homologação em 01/02/2027, produção em 01/03/2027).
- Grupo `gMultaJuros` (`chCTeRef`) no `ide` do CT-e, do CT-e OS e do CT-e Simplificado, para o CT-e de multa e juros de um CT-e anterior.
- `tpEmis` aceita `2` (Contingência Offline) no CT-e, no CT-e OS e no CT-e Simplificado, e deixa de aceitar `5` (FS-DA) no CT-e e no CT-e OS. O evento EPEC deixa de ser aceito pela SEFAZ (o CT-e com `tpEmis=4` ainda é recepcionado); o `Cte.epecCte` continua na biblioteca, mas a SEFAZ vai rejeitá-lo com 629. O DACTE de CT-e com `tpEmis=5` continua sendo impresso.
- `cBenef` dos grupos de ICMS de `TImp` e `TImpOS` ganhou o padrão `[!-ÿ]{8}|[!-ÿ]{10}` (8 ou 10 caracteres).
- Regra do `vTotDFe` (rejeição 365), só de validação, sem mudança de leiaute: em 2026 o `vTotDFe` repete o `vTPrest`; a partir de 2027 soma o IBS e a CBS, que é o que `IbsCbsUtil.calculaVTPrestTot` devolve.
- Novo evento de Apropriação de Crédito Presumido (211110), do tomador de serviço prestado por TAC (NFF ou PAA) ou MEI, autorizado só na SVRS: classe `EvApropriaCredPres`, `Cte.apropriacaoCreditoPresumido(config, evento, valida)`, `ServicosEnum.APROPRIACAO_CREDITO_PRESUMIDO` (o `WebServiceCteUtil` manda sempre para a SVRS, inclusive em contingência SVC) e `EventosEnum.APROPRIACAO_CREDITO_PRESUMIDO`.

#### NT 2026.005 RTC SN v1.00 (Simples Nacional)

- `tpRegimeIBSCBS` (tipo `TRegimeIBSCBS`, valores 1 a 4) no `emit` do CT-e, do CT-e OS e do CT-e Simplificado.
- Grupo `gTribSN` (classe nova `TTribSN`, com `gIBSSN` e `gCBSSN`) em `TTribCTe`, `TTribBPe`, `TTribNFAg` e `TTribNFCom`, e `gTribSN` (`vIBSSN`, `vCBSSN`) em `TIBSCBSTot`.
- Eventos de Tributação do Simples Nacional (412140) e de Cancelamento da Tributação do SN (412141): classes `EvTributacaoSN` e `EvCancTribSN` e códigos `EventosEnum.TRIBUTACAO_SN` e `CANCELAMENTO_TRIBUTACAO_SN`. São gerados pela Administração Tributária, não pelo contribuinte, por isso não há método de envio.
- O `IbsCbsUtil` ainda não monta o `gTribSN` nem o total do SN; quem emite pelo Simples Nacional preenche esses grupos à mão.

#### Testes

- Novo `util/SchemasCteTest`: compila todo XSD da pasta `schemas/`, valida os eventos 211110 e 412141 gerados pelo JAXB contra os XSD e confere a nova estrutura do CT-e Simplificado.
- `WebServiceCteUtilTest`: o evento 211110 vai para a SVRS em toda UF e ambiente, inclusive em contingência SVC.

### Impressão do DACTE (Thymeleaf)

- Novo pacote `br.com.swconsultoria.cte.impressao` com o DACTE do CT-e modelo 57 em A4: template Thymeleaf, HTML e PDF pelo openhtmltopdf. API em `ImpressaoDacteUtil`: `impressaoPadraoCTe(xml)`, `gerarHtml`, `impressaoHtml`, `impressaoPdfByte`, `impressaoPdfArquivo` e `impressaoDireta` (impressora padrão ou `PrintService`). Uso e personalização no `README.md`.
- Substitui o DACTE Jasper da biblioteca Java_Danfe, descontinuada, e imprime tudo o que ele imprimia. Corrige o que o Jasper fazia errado: expedidor sem recebedor (ou o contrário) não saía; a NF em papel saía com a série no lugar do número; a marca/modelo dos veículos novos repetia a cor; o percentual de redução da base do ICMS saía sempre 0,00; as quantidades da carga (`infQ`) ficavam em branco; o protocolo não saía em homologação; `ObsCont` sem `xObs` não saía.
- Acrescenta o quadro do IBS e da CBS (quando o XML traz o grupo `IBSCBS`), DC-e como documento originário, as chaves do CT-e complementado, o `infAdFisco`, a quebra de página com o cabeçalho e a lista de documentos repetidos, e o canhoto opcional (`setExibirCanhoto`).
- QR Code com a zona de silêncio dentro da imagem de 32 mm, sem sobra de arredondamento: 4 módulos no mínimo, como pede a ISO/IEC 18004, e, no QR de contingência (com a assinatura), o bastante para a margem somar 10% do lado, a margem segura do MOC. `ImagemDacteUtil.qrCode` devolve uma imagem com pelo menos o `tamanho` pedido (múltiplo exato dos módulos) e lança `DacteException` para tamanho negativo.
- CNPJ alfanumérico no DACTE: o CNPJ sai com a máscara de CNPJ (`12.ABC.345/0001-95`), e não mais com a de CPF, e a chave de acesso mantém as letras (antes elas eram descartadas e a chave saía com menos de 44 caracteres).
- Código de barras da chave (Code-128C) e QR Code do `infCTeSupl` pelo zxing; logo padrão em `/img/cte.png` (`ImpressaoDacteUtil.PATH_LOGO_CTE`).
- Novas dependências em escopo `compile`, que chegam por transitividade: `thymeleaf` 3.1.2.RELEASE, `openhtmltopdf-pdfbox` 1.0.10 e `zxing` `core`/`javase` 3.2.1 (sem o `jcommander`). Quem não imprime pode excluí-las no próprio `pom.xml`. Com elas vem o `slf4j-api` 2.0.7 do Thymeleaf: projeto com binding SLF4J 1.7 deve fixar a 1.7.
- Nova exceção unchecked `DacteException` para todos os erros da impressão.
- Não cobertos pelo leiaute padrão: CT-e OS, CT-e Simplificado e GTV-e (só com template próprio), o quadro específico dos modais que não são o rodoviário e o DACTE em paisagem.

## v4.00.15

### ⚠️ Breaking Change — Atualização dos tipos da Reforma Tributária (DFeTiposBasicos)

As classes geradas a partir do `DFeTiposBasicos_v1.00.xsd` foram regeneradas conforme o schema atual da SEFAZ. Algumas alterações do schema mudam a API das classes, nos packages `schema_400` e `schema_400_eventos`:

| Classe | Antes | Depois |
|---|---|---|
| `TIS` | `getPISEspec()` / `setPISEspec(String)` | `getAdRemIS()` / `setAdRemIS(String)` |
| `TCompraGovReduzido` | `Object getRefDFeAnt()` / `setRefDFeAnt(Object)` | `List<String> getRefDFeAnt()` |
| `TTribNFGas` | `getGIBSCBSMono()` / `setGIBSCBSMono(TMonofasia)` | removido |
| `TTribNFe`, `TTribNFCe` | `gIBSCBS` do tipo `TCIBS` | `gIBSCBS` do tipo `TCIBSNFe` |
| `TPagAntecipado` | classe existente | removida (tipo não existe mais no schema; usar `TPagRef`) |

#### Como migrar

```java
// ANTES
compraGovReduzido.setRefDFeAnt(chave);
is.setPISEspec("1.0000");

// DEPOIS
compraGovReduzido.getRefDFeAnt().add(chave);
is.setAdRemIS("1.0000");
```

---

### Novidades v4.00.15

- Atualização dos schemas XSD do CT-e (`cteTiposBasico_v4.00.xsd`) e inclusão de `evVincPgto_v4.00.xsd` e `evCancVincPgto_v4.00.xsd`
- Novo campo `ISUFEmit` (inscrição do emitente na Suframa) no grupo `emit` de `TCTe`, `TCTeOS`, `TCTeSimp` e `TGTVe`
- Novos campos `tpPagAnt` e `gPagAntecipado` (com a lista `chDFePagAnt`) no grupo `ide` de `TCTe`, `TCTeOS` e `TCTeSimp`, para pagamento antecipado
- `procEmi` do CT-e e CT-e Simplificado aceita o valor `4` (emissão por Provedor de Autorização e Assinatura - PAA)
- Novas classes geradas nos packages `schema_400` e `schema_400_eventos`: `TALCZFMCBS`, `TALCZFMCBSNFe`, `TCIBSNFe`, `TPagRef`, `TTotalSN`, `TTribItemSN`
- `TCIBS`: novo grupo `gALCZFMCBS`
- `TCompraGov`: novo campo `refDFeAnt`
- `TDevTrib` (`schema_400_eventos`): novo campo `pDevTrib`, alinhado com o `schema_400`

---

## v4.00.14

### ⚠️ Breaking Change — Reorganização dos packages de schemas JAXB

Os packages de schemas gerados via JAXB foram completamente reorganizados. Se você usa esta biblioteca como dependência, **é necessário atualizar os imports** nos seus projetos.

#### Packages anteriores (removidos)

```
br.com.swconsultoria.cte.schema_100.*          (e todos os sub-packages)
br.com.swconsultoria.cte.schema_400.cte.*
br.com.swconsultoria.cte.schema_400.cteOS.*
br.com.swconsultoria.cte.schema_400.evento.*
br.com.swconsultoria.cte.schema_400.retCte.*
br.com.swconsultoria.cte.schema_400.*.<demais sub-packages>
```

#### Novos packages (flat, sem sub-pastas)

| Package novo | Conteúdo |
|---|---|
| `br.com.swconsultoria.cte.schema_400` | Classes do CT-e, CT-eOS e tipos básicos (83 classes) |
| `br.com.swconsultoria.cte.schema_400_eventos` | Classes dos eventos de CT-e (59 classes) |

#### Como migrar

Substitua todos os imports antigos pelos novos packages. Exemplos:

```java
// ANTES
import br.com.swconsultoria.cte.schema_400.cte.TCTe;
import br.com.swconsultoria.cte.schema_400.cteOS.TCTeOS;
import br.com.swconsultoria.cte.schema_400.evento.evCancCTe.TEvento;
import br.com.swconsultoria.cte.schema_100.cte.TCTe;

// DEPOIS
import br.com.swconsultoria.cte.schema_400.TCTe;
import br.com.swconsultoria.cte.schema_400.TCTeOS;
import br.com.swconsultoria.cte.schema_400_eventos.TEvento;
```

> **Regra geral:** qualquer classe relacionada a **eventos** vai para `schema_400_eventos`; todo o restante vai para `schema_400`.

#### Motivo da mudança

Os schemas XSD do CT-e e dos eventos definem tipos compartilhados (ex: `TModTransp`) no mesmo namespace, causando conflito quando gerados juntos. A separação em dois packages flat elimina os conflitos e simplifica a estrutura, reduzindo de 28+ sub-packages para apenas 2 packages.

---

### Novidades v4.00.14

- Atualização dos schemas XSD para versão 4.00 (novos schemas SEFAZ)
- Suporte à **Reforma Tributária — IBS/CBS**: novo utilitário `IbsCbsUtil` para cálculo e preenchimento automático do grupo `IBSCBS` no CT-e e CT-eOS
- Novos DTOs: `CstDTO`, `ClassificacaoTributariaDTO`, `DocumentoCteEnum`
- Atualizado Cacert e certificados Java
