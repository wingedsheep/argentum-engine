package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Academy Researchers
 * {1}{U}{U}
 * Creature — Human Wizard
 * 2/2
 * When this creature enters, you may put an Aura card from your hand onto the battlefield attached
 * to this creature.
 *
 * Danitha, Benalia's Hope's shape narrowed to the hand: a `chooseUpTo(1)` over the hand (choosing
 * nothing is the "you may") moved with `attachTo = Self`. The pool is `couldAttachTo(Self)`, so an
 * Aura that can't legally enchant the Researchers (enchant land, enchant green creature) is never
 * offered (ruling); with the Researchers gone by resolution, the Aura stays in hand (CR 303.4i).
 */
val AcademyResearchers = card("Academy Researchers") {
    manaCost = "{1}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Wizard"
    power = 2
    toughness = 2
    oracleText = "When this creature enters, you may put an Aura card from your hand onto the battlefield " +
        "attached to this creature."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val auras = gather(
                CardSource.FromZone(
                    Zone.HAND,
                    Player.You,
                    GameObjectFilter.Enchantment.withSubtype("Aura").couldAttachTo(EffectTarget.Self)
                )
            )
            val chosen = chooseUpTo(
                1,
                from = auras,
                prompt = "Put an Aura card onto the battlefield attached to Academy Researchers"
            )
            move(chosen, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You), attachTo = EffectTarget.Self)
        }
        description = "When this creature enters, you may put an Aura card from your hand onto the " +
            "battlefield attached to this creature."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "58"
        artist = "Stephen Daniele"
        imageUri = "https://cards.scryfall.io/normal/front/6/c/6ca58c8e-9f40-4ed8-a3ed-a01fe67c600d.jpg?1783946365"
        ruling(
            "2007-07-15",
            "You can't put an Aura card from your hand onto the battlefield this way if that Aura can't legally " +
                "enchant Academy Researchers. For example, you can't put an Aura with \"enchant land\" or " +
                "\"enchant green creature\" onto the battlefield attached to Academy Researchers (unless Academy " +
                "Researchers somehow turned into a land or a green creature before the ability resolved)."
        )
    }
}
