package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.exploit
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val LoathsomeCurator = card("Loathsome Curator") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Gorgon Wizard"
    power = 5
    toughness = 4
    oracleText = "Exploit (When this creature enters, you may sacrifice a creature.)\n" +
        "Menace\n" +
        "When this creature exploits a creature, destroy target creature you don't control with mana value 3 or less."

    keywords(Keyword.MENACE)

    exploit {
        val creature = target(TargetFilter(GameObjectFilter.Creature.youDontControl().manaValueAtMost(3)))
        effect = Effects.Destroy(creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "91"
        artist = "Mila Pesic"
        flavorText = "She collects only the choicest of deaths."
        imageUri = "https://cards.scryfall.io/normal/front/1/1/11a59a6f-6ef0-4acc-8358-a4e2cebdb7d5.jpg?1783926860"
        ruling("2021-06-18", "If the creature with exploit isn't on the battlefield as the exploit ability begins to resolve, you won't get any bonus from the creature with exploit, even if you sacrifice a creature. Because the creature with exploit isn't on the battlefield, its other triggered ability won't trigger.")
        ruling("2021-06-18", "You can't sacrifice more than one creature to any one exploit ability.")
        ruling("2021-06-18", "You choose whether to sacrifice a creature and which creature to sacrifice as the exploit ability resolves.")
        ruling("2021-06-18", "You can sacrifice the creature with exploit if it's still on the battlefield. This will cause its other ability to trigger.")
        ruling("2021-06-18", "A creature with exploit “exploits a creature” when the controller of the exploit ability sacrifices a creature as that ability resolves.")
    }
}
