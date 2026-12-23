package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.namedFromVariable
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.Chooser

val VexingArcanix = card("Vexing Arcanix") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{3}, {T}: Target player chooses a card name, then reveals the top card of their library. If that " +
        "card has the chosen name, that player puts it into their hand. Otherwise, they put it into their " +
        "graveyard and this artifact deals 2 damage to them."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}"), Costs.Tap)
        val player = target(Targets.Player)
        effect = Effects.Pipeline {
            val name = chooseCardName(chooser = Chooser.TargetPlayer)
            val top = gather(CardSource.TopOfLibrary(1, player.asPlayer), revealed = true)
            ifNotEmpty(top) {
                run(Effects.If(
                    Conditions.CollectionContainsMatch(top, GameObjectFilter.Any.namedFromVariable(name)),
                    then = Effects.Pipeline { toHand(top, player.asPlayer) },
                    otherwise = Effects.Pipeline {
                        toGraveyard(top, player.asPlayer)
                        run(Effects.DealDamage(2, player))
                    }
                ))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "344"
        artist = "Randy Gallegos"
        imageUri = "https://cards.scryfall.io/normal/front/0/c/0c9ea118-6a19-4e1b-aa5a-9b2729efc096.jpg?1783947454"
        ruling("2004-10-04", "If the player has no cards in their library, the effect does nothing. It does not cause any damage.")
        ruling("2004-10-04", "The target player names a card on resolution.")
    }
}
