# 🕯️ Atualizar a BancadaCanddle sem textura desconhecida

> Guia rápido para atualizar o modelo do **Blockbench → MCreator**
> no **Black_Candle_Mod** e evitar o bloco roxo/preto.

---

## 1. 🏷️ Nomes: a regra de ouro

Use **só letras minúsculas**, sem espaço e sem acento.

Prefira `snake_case` (palavras separadas por `_`).

| ❌ Errado | ✅ Certo |
| --- | --- |
| `texture este` | `bancadacanddle` |
| `Bancada Nova` | `bancada_nova` |

⚠️ Um único espaço já invalida o caminho da textura.

---

## 2. 🎨 No Blockbench

- [ ] Exporte o modelo em **JSON compatível** com o Minecraft.
- [ ] Confira o mapeamento das texturas no JSON exportado.
- [ ] A textura `0` e a `particle` devem apontar para:

```json
"0": "black_candle:block/bancadacanddle",
"1": "black_candle:block/bancadacanddle_top",
"2": "black_candle:block/bancadacanddle_left",
"3": "black_candle:block/bancadacanddle_right",
"particle": "black_candle:block/bancadacanddle"
```

💡 A `particle` é a textura das partículas ao quebrar o bloco.
Se faltar, o jogo pode mostrar erro ou textura desconhecida.

- [ ] Toda textura nova precisa de **nome próprio**:
  nunca deixe várias chamadas só de `texture`.
- [ ] No modelo convertido para Java, confira também o
  **namespace** `black_candle` e a **pasta** `block`
  de cada textura. Sem namespace, o jogo procura no
  Minecraft vanilla e não encontra.
- [ ] Mantenha a **resolução UV do projeto** coerente:
  neste modelo, `32 × 32`. A textura principal pode ter
  imagem `128 × 128`, mas o **tamanho UV** dela também
  deve ser `32 × 32`; senão a exportação amplia o UV
  dela e a textura sai deslocada/ampliada.

---

## 3. 🧩 No MCreator

- [ ] **Textura do bloco:** `bancadacanddle`
- [ ] **Textura do item:** deixe **vazia**

  Assim o item continua **3D** no inventário e na mão.
  Se preencher, ele vira uma imagem plana.

- [ ] **Transparência:** `CUTOUT_MIPPED`

  Use quando o modelo tiver recorte ou transparência.

> 🔁 **Antes de salvar de novo:** feche e reabra o MCreator se o
> elemento estiver aberto há muito tempo. Isso evita restaurar
> um valor antigo guardado em cache.

---

## 4. 📁 JSON no lugar certo

Não confie só na pasta `models/` da raiz do projeto.

Também não dependa de código customizado no `mcreator.gradle`:
o MCreator pode **regenerar** esse arquivo e apagar o ajuste.

✅ Mantenha o JSON final também neste caminho:

```text
src/main/resources/assets/black_candle/models/custom/bancadacanddle_-_converted.json
```

Ao atualizar o modelo, **sincronize as cópias**:
o JSON novo precisa ser o mesmo nos dois lugares.

---

## 5. 📦 Backup, build e JAR

- [ ] Faça **backup** antes de substituir modelo ou textura.
- [ ] Se o JAR estiver travado, feche o **Minecraft** e o **SKlauncher**.
- [ ] Gere a build.
- [ ] Abra o JAR e confira se existem:

```text
blockstates/
models/block/
models/item/
models/custom/
textures/block/bancadacanddle.png
textures/block/bancadacanddle_top.png
textures/block/bancadacanddle_left.png
textures/block/bancadacanddle_right.png
```

⚠️ Se algo não estiver dentro do JAR, não adianta estar na pasta
do projeto: o jogo só enxerga o que foi empacotado.

---

## 6. 🧪 Teste na Flower_ina_Hurricane

Se você mudou só o conteúdo e a **versão do mod continuou igual**,
o DashLoader pode reutilizar o modelo antigo do cache.

Antes de abrir o jogo, escolha uma opção:

- 🗑️ Limpe ou renomeie a pasta `dashloader-cache`, **ou**
- 🔄 Dentro do jogo, pressione **F3 + T** para recarregar.

### ✅ Teste final em 3 lugares

- [ ] **Inventário** — aparece em 3D e com textura?
- [ ] **Mão do jogador** — aparece em 3D e com textura?
- [ ] **Bloco colocado no mundo** — aparece com textura?

Depois, confira o `latest.log` e procure por:

```text
Missing model
Missing texture
```

Sem esses erros + os 3 testes certos = atualização concluída. 🎉

---

## 7. 🔍 Diagnóstico rápido

| Sintoma | Causa provável |
| --- | --- |
| 🟪 Tudo roxo/preto | Nome, mapeamento, caminho ou JAR |
| 🟪 Só o bloco colocado roxo | Blockstate ou cache do DashLoader |
| 🖼️ Item plano, sem 3D | Textura do item preenchida |

### Ordem de conferência

1. 🏷️ Nome da textura sem espaço, em minúsculas.
2. 🎨 Mapeamento `0` e `particle` no JSON.
3. 📁 JSON em `models/custom/` dentro de `src/main/resources`.
4. 📦 Arquivos presentes dentro do JAR.
5. 🗑️ Cache `dashloader-cache` limpo/renomeado.
6. 📜 `latest.log` sem `Missing model` / `Missing texture`.
