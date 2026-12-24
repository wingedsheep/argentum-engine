package com.wingedsheep.mtg.sets.definitions.c19.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PreventDamage
import com.wingedsheep.sdk.scripting.events.DamageType
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SevinneTheChronoclasm = card("Sevinne, the Chronoclasm") {
    manaCost = "{2}{U}{R}{W}"
    colorIdentity = "WUR"
    typeLine = "Legendary Creature — Human Wizard"
    power = 2
    toughness = 2
    oracleText = "Prevent all damage that would be dealt to Sevinne.\n" +
        "Whenever you cast your first instant or sorcery spell from your graveyard each turn, copy that " +
        "spell. You may choose new targets for the copy."

    replacementEffect(
        PreventDamage(
            amount = null,
            appliesTo = EventPattern.DamageEvent(recipient = Recipient.Self, damageType = DamageType.Any),
        ),
    )

    triggeredAbility {
        trigger = Triggers.you.castsNth(1, GameObjectFilter.InstantOrSorcery.cast(Zone.GRAVEYARD).ownedByYou())
        effect = Effects.CopyTargetSpell(EffectTarget.TriggeringEntity)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "49"
        artist = "Zoltan Boros"
        flavorText = "\"The best moments are worth reliving.\""
        imageUri = "https://cards.scryfall.io/normal/front/2/c/2c209efe-b4dc-44a3-bd45-d647f5680cbe.jpg?1783932797"
        ruling("2019-08-23", "You can't choose to pay any additional costs for the copy. However, effects based on any additional costs that were paid for the original spell are copied as though those same costs were paid for the copy too.")
        ruling("2019-08-23", "The copy that Sevinne's ability creates is created on the stack, so it's not \"cast.\" Abilities that trigger when a player casts a spell won't trigger. Any of that spell's effects that apply only if it was cast from a graveyard won't apply.")
        ruling("2019-08-23", "Sevinne's ability will copy any instant or sorcery spell, not just one with targets.")
        ruling("2019-08-23", "If the spell that's copied is modal (that is, it says \"Choose one —\" or the like), the copy will have the same mode or modes. You can't choose different ones.")
        ruling("2019-08-23", "If you cast an instant or sorcery spell from your graveyard before Sevinne enters the battlefield during the same turn, its last ability can't trigger that turn.")
        ruling("2019-08-23", "If the spell that's copied has an X whose value was determined as it was cast, the copy has the same value of X.")
        ruling("2019-08-23", "The copy will have the same targets as the spell it's copying unless you choose new ones. You may change any number of the targets, including all of them or none of them. The new targets must be legal.")
        ruling("2019-08-23", "A copy is created even if the spell that caused Sevinne's ability to trigger has been countered by the time that ability resolves. The copy resolves before the original spell.")
    }
}
