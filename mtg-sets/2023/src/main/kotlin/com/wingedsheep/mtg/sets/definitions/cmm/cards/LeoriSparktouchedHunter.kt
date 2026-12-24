package com.wingedsheep.mtg.sets.definitions.cmm.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LeoriSparktouchedHunter = card("Leori, Sparktouched Hunter") {
    manaCost = "{U}{R}{W}"
    colorIdentity = "WUR"
    typeLine = "Legendary Creature — Elemental Cat"
    power = 3
    toughness = 3
    oracleText = "Flying, vigilance\n" +
        "Whenever Leori deals combat damage to a player, choose a planeswalker type. Until end of turn, " +
        "whenever you activate an ability of a planeswalker of that type, copy that ability. You may " +
        "choose new targets for the copies."

    keywords(Keyword.FLYING, Keyword.VIGILANCE)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.ChooseAction(Subtype.ALL_PLANESWALKER_TYPES.map { type ->
            EffectChoice(
                type,
                Effects.CreateDelayedTrigger(
                    trigger = Triggers.you.activatesAbility(of = GameObjectFilter.Planeswalker.withSubtype(type)),
                    effect = Effects.CopyTargetSpellOrAbility(EffectTarget.TriggeringEntity)
                )
            )
        })
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "709"
        artist = "John Tedrick"
        imageUri = "https://cards.scryfall.io/normal/front/3/4/342979de-041e-4026-94c5-fc457ecde95d.jpg?1783915490"
        ruling("2023-07-28", "If the loyalty ability has -X in its cost, the copy uses the same value of X.")
        ruling("2023-07-28", "You must choose an existing planeswalker type, such as Chandra or Guff.")
        ruling("2023-07-28", "The delayed triggered ability created by Leori's last ability, as well as the copy it creates, resolve before the ability that caused it to trigger. They resolve even if that ability is countered.")
        ruling("2023-07-28", "Copying a loyalty ability doesn't add or remove loyalty counters from any object.")
    }
}
