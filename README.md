# Ask Automatio for Jmix

Adds an action to the lists of a [Jmix](https://www.jmix.io) application: a person selects a record, types a question, and an AI agent looks it up on the web. The answer appears in the dialog with links to the pages it used.

A large language model at [automatio.ai](https://automatio.ai) writes the answer. It can be wrong: check the sources.

![A question about a dog in the Jmix Petclinic, with the answer](docs/answer.png)

The picture shows the Petclinic of Jmix with one record changed to a dog, and an answer the agent wrote.

## Add it

| Add-on | Jmix |
| --- | --- |
| 3.1.0 | 3.1 |

```groovy
implementation 'io.github.automatio-co:automatio-jmix-starter:3.1.0'
```

Make an API key at [automatio.ai](https://automatio.ai) under Integrations, API keys, and switch on agent runs for it. An account is free to start, with 1,000 credits and no card; paid plans start at $18 a month. Each question uses credits of the owner of the key, whoever asks it.

```properties
automatio.api-key=${AUTOMATIO_API_KEY}
```

Add the action and a button to a list view:

```xml
<dataGrid id="petsDataGrid" dataContainer="petsDc">
    <actions>
        <action id="ask" type="automatio_ask"/>
    </actions>
</dataGrid>
```

```xml
<button id="askBtn" action="petsDataGrid.ask"/>
```

Allow it for the roles that may ask. Others do not see the button:

```java
@SpecificPolicy(resources = "automatio.ask")
void askAutomatio();
```

In a detail view, open the same dialog from your own button:

```java
@Autowired
private AskDialogs askDialogs;

@Subscribe("askBtn")
public void onAsk(ClickEvent<JmixButton> event) {
    askDialogs.open(getEditedEntity());
}
```

## What is sent

Only the question and the text in the field "Sent along with the question", and only when the person presses **Ask**. The field starts with the name of the entity and its attributes as the application shows them. An attribute is left out when the person may not read it, when it is not loaded in the list, when it is a system attribute such as an id or a version, and when it is a collection. Everything can be changed or deleted before it is sent.

The key stays on the server. It goes only to automatio.ai.

To use a key of each customer or a proxy, make a bean that extends `AutomatioClients` and mark it `@Primary`.

## Tests

On every change `.github/workflows/ci.yml` takes the Petclinic of Jmix, adds the add-on as described above and works it in a real browser with Jmix 3.1.1 and 3.1.2: the text of the record, a line taken out by hand, the question, the answer, and a role without the permission. A small program in `test/` plays automatio.ai there and gives back an answer the real agent wrote.

Not tested: the code for a detail view above, other versions of Jmix, and the preview of Jmix Studio. The texts are in English; write your own in the messages of your application under the keys of [messages.properties](automatio-jmix/src/main/resources/ai/automatio/jmix/messages.properties).

## Licence

Apache-2.0. Questions: support@automatio.ai or an issue here.
