package com.wingedsheep.mtg.sets.definitions.cmm.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantFlashToSpellType
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SkitteringCicada = card("Skittering Cicada") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Creature — Insect"
    power = 2
    toughness = 2
    oracleText = "Flash\n" +
        "You may cast colorless spells as though they had flash.\n" +
        "Whenever you cast a colorless spell, until end of turn, this creature gains trample and gets " +
        "+X/+X, where X is that spell's mana value."

    keywords(Keyword.FLASH)

    staticAbility {
        ability = GrantFlashToSpellType(filter = GameObjectFilter.Any.withCardPredicate(CardPredicate.IsColorless), controllerOnly = true)
    }

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withCardPredicate(CardPredicate.IsColorless))
        effect = Effects.GrantKeyword(Keyword.TRAMPLE, EffectTarget.Self) then
            Effects.ModifyStats(DynamicAmounts.triggeringSpellManaValue(), DynamicAmounts.triggeringSpellManaValue(), EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "717"
        artist = "Denis Zhbankov"
        imageUri = "https://cards.scryfall.io/normal/front/d/3/d3a83be9-856d-4c30-95f5-da72a5ac8263.jpg?1783915486"
        ruling("2023-07-28", "If the colorless spell has {X} in its mana cost, use the value chosen for X when calculating that spell's mana value.")
        ruling("2023-07-28", "Skittering Cicada's second ability applies only to casting spells. It does not, for example, change when you may activate abilities that can be activated \"only as a sorcery.\"")
        ruling("2023-07-28", "Skittering Cicada's last ability resolves before the spell that caused it to trigger. It resolves even if that spell is countered.")
    }
}
