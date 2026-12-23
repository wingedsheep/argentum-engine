package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource

val ElementalAugury = card("Elemental Augury") {
    manaCost = "{U}{B}{R}"
    colorIdentity = "UBR"
    typeLine = "Enchantment"
    oracleText = "{3}: Look at the top three cards of target player's library, then put them back in any order."

    activatedAbility {
        cost = Costs.Mana("{3}")
        val player = target(Targets.Player)
        effect = Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(3, player.asPlayer))
            toLibraryTop(top, player.asPlayer)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "286"
        artist = "Anthony S. Waters"
        flavorText = "\"It is the changing of perception that is important.\"\n—Gerda Äagesdotter, Archmage of the Unseen"
        imageUri = "https://cards.scryfall.io/normal/front/6/2/62bbff2a-5109-400a-961b-eacffb9aed67.jpg?1783947467"
    }
}
