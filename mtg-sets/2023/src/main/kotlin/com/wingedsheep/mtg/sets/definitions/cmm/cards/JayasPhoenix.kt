package com.wingedsheep.mtg.sets.definitions.cmm.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val JayasPhoenix = card("Jaya's Phoenix") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Phoenix"
    power = 3
    toughness = 3
    oracleText = "Flying, haste\n" +
        "Whenever this creature deals combat damage to a player or planeswalker, copy the next loyalty " +
        "ability you activate this turn when you activate it. You may choose new targets for the copy.\n" +
        "Whenever you cast a planeswalker spell, you may return this card from your graveyard to the " +
        "battlefield."

    keywords(Keyword.FLYING, Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayerOrPlaneswalker)
        effect = Effects.CreateDelayedTrigger(
            trigger = Triggers.you.activatesAbility(loyalty = true),
            fireOnce = true,
            effect = Effects.CopyTargetSpellOrAbility(EffectTarget.TriggeringEntity)
        )
    }

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Planeswalker)
        triggerZone = Zone.GRAVEYARD
        optional = true
        effect = Effects.PutOntoBattlefieldFromGraveyard(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "738"
        artist = "Justyna Dura"
        imageUri = "https://cards.scryfall.io/normal/front/a/c/aca45c6b-8cce-44db-9f5b-fa66075db6f6.jpg?1783915480"
        ruling("2023-07-28", "Copying a loyalty ability doesn't add or remove loyalty counters from any object.")
        ruling("2023-07-28", "The copy of the loyalty ability resolves before the loyalty ability it's copying. It resolves even if that loyalty ability is countered.")
        ruling("2023-07-28", "If the loyalty ability has -X in its cost, the copy uses the same value of X.")
    }
}
