package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.EntersWithCharacteristics
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PrincessYue = card("Princess Yue") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Human Noble Ally"
    power = 3
    toughness = 2
    oracleText = "When Princess Yue dies, if she was a nonland creature, return this card to the battlefield tapped " +
        "under your control. She's a land named Moon. She gains \"{T}: Add {C}.\" (She's still legendary.)\n" +
        "{T}: Scry 2."

    triggeredAbility {
        trigger = Triggers.self.matching(GameObjectFilter.Creature.withCardPredicate(CardPredicate.IsNonland)).dies()
        effect = Effects.PutOntoBattlefieldFromGraveyard(
            EffectTarget.Self, tapped = true, underYourControl = true,
            entersWith = EntersWithCharacteristics(cardTypes = setOf(CardType.LAND), name = "Moon")
        ) then Effects.GrantActivatedAbility(
            grantedActivatedAbility {
                cost = Costs.Tap
                effect = Effects.AddColorlessMana(1)
                manaAbility = true
                timing = TimingRule.ManaAbility
            },
            EffectTarget.Self, Duration.Permanent
        )
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.Scry(2)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "95"
        artist = "Masateru Ikeda"
        imageUri = "https://cards.scryfall.io/normal/front/1/e/1ebccc72-45d3-441c-9680-704f9f61ce67.jpg?1783904827"
        ruling("2025-10-02", "You cannot have multiple legendary permanents with the same name on the battlefield at the same time. However, Princess Yue's name becomes Moon when she returns to the battlefield as a land. Notably, you can control a legendary creature named Princess Yue and a legendary land named Moon at the same time.")
        ruling("2025-10-02", "When Princess Yue returns to the battlefield as a land named Moon, she is no longer a creature. That's rough, buddy.")
    }
}
