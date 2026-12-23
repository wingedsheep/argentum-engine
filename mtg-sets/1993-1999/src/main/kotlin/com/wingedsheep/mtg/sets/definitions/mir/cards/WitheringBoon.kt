package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val WitheringBoon = card("Withering Boon") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "As an additional cost to cast this spell, pay 3 life.\n" +
        "Counter target creature spell."

    additionalCost(Costs.additional.PayLife(3))

    spell {
        target(TargetFilter.CreatureSpellOnStack)
        effect = Effects.CounterSpell()
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "152"
        artist = "Robert Bliss"
        flavorText = "\"Life for life: this is the immutable law.\"\n—Panya, Granger Guildmage"
        imageUri = "https://cards.scryfall.io/normal/front/6/e/6e6499cb-6073-4c94-8c82-47f489094df5.jpg?1783947084"
        ruling("2008-04-01", "A “creature spell” is any spell with the type Creature, even if it has other types such as Artifact or Enchantment. Older cards of type Summon are also Creature spells.")
        ruling("2005-11-01", "The payment of 3 life is an additional cost of casting the spell.")
    }
}
