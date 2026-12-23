package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetChooser

/**
 * Evangelize — Time Spiral #16 (canonical printing)
 * {4}{W} · Sorcery
 *
 * Buyback {2}{W}{W}
 * Gain control of target creature of an opponent's choice they control.
 *
 * The opponent picks as the spell is cast, before it is paid for, and picks among their own creatures
 * ([TargetChooser.ControllingOpponent]): the target stays tied to that opponent while the spell is on
 * the stack.
 */
val Evangelize = card("Evangelize") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Buyback {2}{W}{W} (You may pay an additional {2}{W}{W} as you cast this spell. If you do, put this card into your hand as it resolves.)\n" +
        "Gain control of target creature of an opponent's choice they control."

    keywordAbility(KeywordAbility.buyback("{2}{W}{W}"))

    spell {
        val creature = target(TargetFilter.CreatureOpponentControls, chooser = TargetChooser.ControllingOpponent)
        effect = Effects.GainControl(creature, Duration.Permanent)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "16"
        artist = "Randy Elliott"
        imageUri = "https://cards.scryfall.io/normal/front/0/f/0f58e1aa-587c-4f89-9552-1128c8c2da1a.jpg?1783943256"
        ruling("2006-09-25", "When you put the spell on the stack, you choose an opponent, then that opponent chooses the target. This is not a choice made on resolution.")
        ruling("2006-09-25", "The target of the spell is a creature the chosen opponent controls. As Evangelize resolves, if the target isn't a creature controlled by the chosen opponent, Evangelize won't resolve. If Evangelize's target is changed (via Shunt, for example), the new target must be a creature controlled by the chosen opponent.")
    }
}
