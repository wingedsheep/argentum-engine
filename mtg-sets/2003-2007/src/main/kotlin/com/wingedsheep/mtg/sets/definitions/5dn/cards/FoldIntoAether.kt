package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val FoldIntoAether = card("Fold into Aether") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Counter target spell. If that spell is countered this way, its controller may put a creature card " +
        "from their hand onto the battlefield."

    spell {
        val spell = target(TargetFilter.SpellOnStack)
        effect = Effects.Pipeline {
            val caster = storePlayer(Player.ControllerOf("that spell", spell))
            val countered = runStoringCollection { Effects.CounterSpell(storeCounteredAs = it) }
            ifThen(Conditions.CollectionContainsMatch(countered)) {
                forEachPlayer(caster.asPlayers) {
                    run(Patterns.Hand.putFromHand(GameObjectFilter.Creature))
                }
            }
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "31"
        artist = "Anthony S. Waters & Cara Mitten"
        flavorText = "Æther portals drift across Mirrodin's surface, dragging creatures across time and space."
        imageUri = "https://cards.scryfall.io/normal/front/6/1/615157d6-0160-417b-b06c-0e253b306c37.jpg?1783944404"
        ruling("2004-12-01", "If the spell isn’t countered (because it’s a spell that can’t be countered, for example), nothing happens.")
        ruling("2004-12-01", "If your Fold into Aether counters a spell you control, you get to put a creature card from your hand onto the battlefield.")
    }
}
