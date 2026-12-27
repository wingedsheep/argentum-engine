package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.DoubleDamage
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AnthemOfRakdos = card("Anthem of Rakdos") {
    manaCost = "{2}{B}{R}{R}"
    colorIdentity = "BR"
    typeLine = "Enchantment"
    oracleText = "Whenever a creature you control attacks, it gets +2/+0 until end of turn and this enchantment " +
        "deals 1 damage to you.\n" +
        "Hellbent — As long as you have no cards in hand, if a source you control would deal damage to a " +
        "permanent or player, it deals double that damage to that permanent or player instead."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl()).attacks()
        effect = Effects.ModifyStats(2, 0, EffectTarget.TriggeringEntity) then
            Effects.DealDamage(1, EffectTarget.Controller)
    }

    replacementEffect(
        DoubleDamage(
            restrictions = listOf(Conditions.EmptyHand),
            appliesTo = EventPattern.DamageEvent(
                source = GameObjectFilter.Any.youControl(),
                recipient = Recipient.Any,
            ),
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "102"
        artist = "Ralph Horsley"
        imageUri = "https://cards.scryfall.io/normal/front/e/a/ea00d757-0ea9-4123-89f6-0a437d7fd33d.jpg?1783943407"
        ruling("2006-05-01", "The hellbent ability doubles the damage dealt to you by Anthem of Rakdos itself.")
        ruling(
            "2006-05-01",
            "The first ability triggers once for each creature you attack with. If you attack with three " +
                "creatures, for example, they’ll each get +2/+0 and you’ll be dealt 3 damage."
        )
        ruling(
            "2006-05-01",
            "If damage that would be dealt to a player or creature is affected by both Anthem of Rakdos and a " +
                "damage prevention effect, that player or that creature’s controller chooses the order to apply the " +
                "effects. In most cases that player will want to prevent damage, then double what’s left."
        )
        ruling(
            "2006-05-01",
            "If a source you control would deal damage to multiple creatures and/or players simultaneously, all " +
                "of that damage is doubled."
        )
    }
}
