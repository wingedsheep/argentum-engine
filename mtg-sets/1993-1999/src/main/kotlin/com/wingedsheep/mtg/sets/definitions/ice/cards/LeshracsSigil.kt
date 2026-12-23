package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LeshracsSigil = card("Leshrac's Sigil") {
    manaCost = "{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "Whenever an opponent casts a green spell, you may pay {B}{B}. If you do, look at that player's " +
        "hand and choose a card from it. The player discards that card.\n" +
        "{B}{B}: Return this enchantment to its owner's hand."

    triggeredAbility {
        trigger = Triggers.anOpponent.casts(GameObjectFilter.Any.withColor(Color.GREEN))
        effect = Effects.MayPay(
            cost = ManaCost.parse("{B}{B}"),
            then = Effects.Pipeline {
                val caster = Player.TriggeringPlayer
                run(Effects.LookAtHand(EffectTarget.PlayerRef(caster)))
                val hand = gather(CardSource.FromZone(Zone.HAND, caster))
                val chosen = chooseExactly(1, hand, prompt = "Choose a card for that player to discard", alwaysPrompt = true)
                discard(chosen, caster)
            }
        )
    }
    activatedAbility {
        cost = Costs.Mana("{B}{B}")
        effect = Effects.Move(EffectTarget.Self, Zone.HAND)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "144"
        artist = "Drew Tucker"
        imageUri = "https://cards.scryfall.io/normal/front/a/d/ad5ba7ee-d6df-4b62-a8a1-c81e6fca392a.jpg?1783947498"
    }
}
