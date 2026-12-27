package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AdditionalManaOnSourceTap
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

private val SasayaOrochiAscendantUpright = card("Sasaya, Orochi Ascendant") {
    manaCost = "{1}{G}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Snake Monk"
    power = 2
    toughness = 3
    oracleText = "Reveal your hand: If you have seven or more land cards in your hand, flip Sasaya."

    activatedAbility {
        cost = Costs.RevealHand
        effect = Effects.If(
            condition = Conditions.CompareAmounts(
                DynamicAmounts.zone(Player.You, Zone.HAND, GameObjectFilter.Land).count(),
                ComparisonOperator.GTE, 7
            ),
            then = Effects.Flip()
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "145"
        artist = "Christopher Moeller"
        imageUri = "https://cards.scryfall.io/normal/front/d/2/d224c50f-8146-4c91-9401-04e5bd306d02.jpg?1783944135"
        ruling("2005-06-01", "Sasaya's Essence has a triggered mana ability. Like activated mana abilities, the triggered mana ability doesn't use the stack.")
        ruling("2005-06-01", "If Sasaya's Essence's controller has four Forests and taps one of them for {G}, the Essence will add {G}{G}{G} for a total of {G}{G}{G}{G}.")
        ruling("2005-06-01", "The triggered mana ability counts the number of other lands with that same name and adds that much mana. The type (that is, the color of mana or colorless mana) is the same as the mana the land just produced.")
        ruling("2005-06-01", "If Sasaya's Essence's controller has two Brushlands and taps one of them for {W}, Sasaya's Essence adds another {W}. It won't produce {G} or {C} unless the land was tapped for {G} or {C} instead.")
        ruling("2005-06-01", "Each Ascendant is legendary in both its unflipped and flipped forms. This means that effects that look for legendary creature cards, such as Time of Need and Captain Sisay, can find an Ascendant.")
        ruling("2005-06-01", "If Sasaya's Essence's controller has four Mossfire Valley and taps one of them for {R}{G}, the Essence will add three mana (one for each other Mossfire Valley) of any combination of {R} and/or {G}.")
        ruling("2005-06-01", "You don't need to have seven lands in hand to reveal your hand. You leave your hand revealed until the ability resolves. If you don't have seven or more land cards in your hand at that time, the effect does nothing.")
        ruling("2005-06-01", "You don't need to tap Sasaya to use its ability, so you can activate the ability on the turn Sasaya comes under your control.")
    }
}

private val SasayasEssence = card("Sasaya's Essence") {
    manaCost = "{1}{G}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Enchantment"
    power = 2
    toughness = 3
    oracleText = "Whenever a land you control is tapped for mana, add an additional one mana of any type that land produced for each other land you control with the same name as it."

    staticAbility {
        ability = AdditionalManaOnSourceTap(
            sourceFilter = GameObjectFilter.Land.youControl(),
            amount = DynamicAmounts.battlefield(
                Player.You, GameObjectFilter.Land
                    .sharingNameWith(EffectTarget.TriggeringEntity)
                    .otherThan(EffectTarget.TriggeringEntity)
            ).count()
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "145"
        artist = "Christopher Moeller"
        imageUri = "https://cards.scryfall.io/normal/front/d/2/d224c50f-8146-4c91-9401-04e5bd306d02.jpg?1783944135"
        ruling("2005-06-01", "Sasaya's Essence has a triggered mana ability. Like activated mana abilities, the triggered mana ability doesn't use the stack.")
        ruling("2005-06-01", "If Sasaya's Essence's controller has four Forests and taps one of them for {G}, the Essence will add {G}{G}{G} for a total of {G}{G}{G}{G}.")
        ruling("2005-06-01", "The triggered mana ability counts the number of other lands with that same name and adds that much mana. The type (that is, the color of mana or colorless mana) is the same as the mana the land just produced.")
        ruling("2005-06-01", "If Sasaya's Essence's controller has two Brushlands and taps one of them for {W}, Sasaya's Essence adds another {W}. It won't produce {G} or {C} unless the land was tapped for {G} or {C} instead.")
        ruling("2005-06-01", "Each Ascendant is legendary in both its unflipped and flipped forms. This means that effects that look for legendary creature cards, such as Time of Need and Captain Sisay, can find an Ascendant.")
        ruling("2005-06-01", "If Sasaya's Essence's controller has four Mossfire Valley and taps one of them for {R}{G}, the Essence will add three mana (one for each other Mossfire Valley) of any combination of {R} and/or {G}.")
        ruling("2005-06-01", "You don't need to have seven lands in hand to reveal your hand. You leave your hand revealed until the ability resolves. If you don't have seven or more land cards in your hand at that time, the effect does nothing.")
        ruling("2005-06-01", "You don't need to tap Sasaya to use its ability, so you can activate the ability on the turn Sasaya comes under your control.")
    }
}

val SasayaOrochiAscendant: CardDefinition = CardDefinition.flipCard(
    unflipped = SasayaOrochiAscendantUpright,
    flipped = SasayasEssence
)
