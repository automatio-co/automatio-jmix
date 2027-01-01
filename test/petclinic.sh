#!/usr/bin/env bash
# Takes the Petclinic of Jmix and adds the add-on, as the README says. petclinic.sh <version of Jmix>
set -euo pipefail
git clone -q https://github.com/jmix-framework/jmix-petclinic petclinic
git -C petclinic checkout -q 71cd2fc0c912142a9fb4c2d6421aabd018090660
here=$PWD; cd petclinic
sed -i "s/^    bomVersion = .*/    bomVersion = '$1'/; s/^    mavenCentral()/    mavenLocal()\n    mavenCentral()/" build.gradle
sed -i "s/^dependencies {/dependencies {\n    implementation 'io.github.automatio-co:automatio-jmix-starter:3.1.0'/" build.gradle
echo "automatio.api-key=test-key" >> src/main/resources/application.properties
list=src/main/resources/io/jmix/petclinic/view/pet/pet/pet-list-view.xml
sed -i 's#^\( *\)<action id="remove" type="list_remove"/>#&\n\1<action id="ask" type="automatio_ask"/>#; s#^\( *\)<button id="removeBtn".*#&\n\1<button id="askBtn" action="petsDataGrid.ask"/>#' "$list"
grep -n automatio_ask "$list"; grep -n askBtn "$list"
# A pet with a real breed, so that there is something to look up.
sed -i "s/'Pikachu'/'Bella'/; s/'Electric'/'Beagle'/" $(grep -rlE "Pikachu|'Electric'" src/main/resources)
mkdir -p src/main/java/ai/automatio
cp "$here/test/app/StandIn.java" src/main/java/ai/automatio/
cp "$here/test/app/StandInClients.java" src/main/java/io/jmix/petclinic/
