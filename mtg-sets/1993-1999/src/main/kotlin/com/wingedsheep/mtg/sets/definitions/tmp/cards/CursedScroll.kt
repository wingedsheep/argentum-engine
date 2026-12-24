package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.namedFromVariable
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val CursedScroll = card("Cursed Scroll") {
    manaCost = "{1}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{3}, {T}: Choose a card name, then reveal a card at random from your hand. If that card has the " +
        "chosen name, this artifact deals 2 damage to any target."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}"), Costs.Tap)
        val t = target(Targets.Any)
        effect = Effects.Pipeline {
            val name = chooseCardName()
            val shown = chooseRandom(1, gather(Zone.HAND))
            reveal(shown)
            ifNotEmpty(shown, GameObjectFilter.Any.namedFromVariable(name)) {
                run(Effects.DealDamage(2, t))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "281"
        artist = "D. Alexander Gregory"
        imageUri = "https://cards.scryfall.io/normal/front/3/1/31415b9b-fb30-4132-a9a3-795b4573a901.jpg?1783946606"
        ruling("2008-08-01", "If you have no cards in hand, you still have to name a card. Then you fail to reveal one (since there aren’t any). Since the named card wasn’t revealed, no damage is dealt.")
    }
}
