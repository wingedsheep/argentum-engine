package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Kabira Evangel
 * {2}{W}
 * Creature — Human Cleric Ally
 * 2/3
 * Whenever this creature or another Ally you control enters, you may choose a color. If you do,
 * Allies you control gain protection from the chosen color until end of turn.
 *
 * Rally trigger as on Makindi Shieldmate; the "you may choose" is `optional = true`, and the
 * grant mirrors Brave the Elements over Allies you control.
 */
val KabiraEvangel = card("Kabira Evangel") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Cleric Ally"
    power = 2
    toughness = 3
    oracleText = "Whenever this creature or another Ally you control enters, you may choose a color. " +
        "If you do, Allies you control gain protection from the chosen color until end of turn."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Permanent.withSubtype("Ally").youControl()).enters()
        optional = true
        effect = Effects.ChooseColorThen(
            Effects.ForEachInGroup(
                GroupFilter(GameObjectFilter.Permanent.withSubtype("Ally").youControl()),
                Effects.GrantProtectionFromChosenColor(EffectTarget.IterationEntity)
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "15"
        artist = "Eric Deschamps"
        imageUri = "https://cards.scryfall.io/normal/front/5/7/57f05d96-42d5-4e1d-a9c6-229a3f42dda9.jpg?1783942172"
    }
}
