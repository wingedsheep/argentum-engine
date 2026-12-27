package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Aetherplasm = card("Aetherplasm") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Illusion"
    power = 1
    toughness = 1
    oracleText = "Whenever this creature blocks a creature, you may return this creature to its owner's hand. If you do, you may put a creature card from your hand onto the battlefield blocking that creature."

    triggeredAbility {
        trigger = Triggers.self.blocks(GameObjectFilter.Creature)
        effect = Effects.May(
            sourceRequiredZone = Zone.BATTLEFIELD,
            prompt = "Return this creature to its owner's hand?",
            effect = Effects.ReturnToHand(EffectTarget.Self) then Effects.Pipeline {
                // The returned card can itself be chosen.
                val creature = chooseUpTo(
                    1, gather(Zone.HAND, filter = GameObjectFilter.Creature),
                    prompt = "Put a creature card from your hand onto the battlefield blocking the attacker?"
                )
                val entered = moveTracked(creature, CardDestination.ToZone(Zone.BATTLEFIELD))
                ifNotEmpty(entered) {
                    run(Effects.BecomeBlocking(entered.asTarget, EffectTarget.TriggeringEntity, entering = true))
                }
            },
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "22"
        artist = "Nottsuo"
        flavorText = "Its fickle form holds hints of a thousand former identities."
        imageUri = "https://cards.scryfall.io/normal/front/9/5/95bee334-c56e-4221-97ed-bea73a61b812.jpg"
        ruling("2006-02-01", "If you want, you can return Aetherplasm to your hand and not put anything onto the battlefield. The attacking creature will still be considered blocked, so it won't be able to deal combat damage to you unless it has trample or a similar ability.")
        ruling("2006-02-01", "Aetherplasm will return to your hand before any combat damage is assigned.")
        ruling("2006-02-01", "The creature you put onto the battlefield from your hand is blocking the attacking creature, even if the block couldn't legally be declared (for example, if that creature enters tapped, or it can't block, or the attacking creature has protection from it).")
        ruling("2006-02-01", "The creature you put onto the battlefield may be the Aetherplasm you just returned to your hand. This allows it to dodge abilities like Deathgazer's.")
        ruling("2024-01-12", "Although the creature that enters the battlefield is blocking, it was never declared as a blocking creature for the purposes of abilities that trigger whenever a creature blocks (such as Aetherplasm's ability, for example).")
    }
}
