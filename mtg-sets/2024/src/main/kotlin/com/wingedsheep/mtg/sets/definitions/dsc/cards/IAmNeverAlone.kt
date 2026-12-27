package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.core.Supertype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val IAmNeverAlone = card("I Am Never Alone") {
    colorIdentity = ""
    typeLine = "Scheme"
    oracleText = "When you set this scheme in motion, create a token that's a copy of your commander, except it's not legendary."

    triggeredAbility {
        trigger = VariantTriggers.setInMotion()
        effect = Effects.Pipeline {
            val commanders = gather(
                CardSource.FromMultipleZones(
                    zones = listOf(Zone.COMMAND, Zone.BATTLEFIELD, Zone.GRAVEYARD, Zone.EXILE, Zone.HAND, Zone.LIBRARY, Zone.STACK),
                    player = Player.Each,
                    filter = GameObjectFilter.Any.commander().ownedByYou()
                )
            )
            val commander = chooseExactly(1, commanders, prompt = "Choose your commander").asTarget
            run(Effects.CreateTokenCopyOfTarget(commander, removedSupertypes = setOf(Supertype.LEGENDARY)))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "335"
        artist = "Marcela Bolívar"
        imageUri = "https://cards.scryfall.io/normal/front/b/e/beb6fa82-0b01-457f-9d74-288241d63424.jpg?1783909558"
        ruling("2024-09-20", "Except for the stated exception, the token created by I Am Never Alone's ability copies exactly what was printed on the original card and nothing else (unless the original is copying something else; see below). It doesn't copy whether that commander is tapped or untapped, whether it has any counters on it or Auras and Equipment attached to it, or any non-copy effects that have changed its power, toughness, types, color, and so on.")
        ruling("2024-09-20", "Any enters abilities of the copied commander will trigger when the token enters. Any \"as [this creature] enters\" or \"[this creature] enters with\" abilities of the copied commander will also work.")
        ruling("2024-09-20", "This effect can find your commander in all zones, including your library or hand and the stack.")
        ruling("2024-09-20", "If the copied commander has {X} in its mana cost, X is 0 unless it's a spell on the stack. In that situation, X is the value chosen for the spell.")
        ruling("2024-09-20", "If the copied commander is copying something else, then the token enters as whatever that creature copied, with the stated exception.")
        ruling("2024-09-20", "The token created won't be considered your commander. Similarly, spells that are copies of your commander aren't considered your commander.")
    }
}
