package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule

/**
 * Drumhunter — Shards of Alara #129 (canonical printing)
 * {3}{G} · Creature — Human Druid Warrior · 2/2
 *
 * At the beginning of your end step, if you control a creature with power 5 or greater, you may
 * draw a card.
 * {T}: Add {C}.
 *
 * The "if" is an intervening-if (CR 603.4), so it rides on `interveningIf` — the same shape as
 * [ExuberantFirestoker].
 */
val Drumhunter = card("Drumhunter") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Human Druid Warrior"
    power = 2
    toughness = 2
    oracleText = "At the beginning of your end step, if you control a creature with power 5 or greater, " +
        "you may draw a card.\n{T}: Add {C}."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        interveningIf = Conditions.YouControl(GameObjectFilter.Creature.powerAtLeast(5))
        optional = true
        effect = Effects.DrawCards(1)
        description = "At the beginning of your end step, if you control a creature with power 5 or greater, " +
            "you may draw a card."
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "129"
        artist = "Jim Murray"
        flavorText = "\"I feel the vine-rhythm as my friends drive the beast to me. I will not miss my mark.\""
        imageUri = "https://cards.scryfall.io/normal/front/9/d/9d83b664-a17e-4a48-8b9a-bd3af2d9cd87.jpg"
        ruling(
            "2008-10-01",
            "The first ability has an “intervening ‘if’ clause.” That means (1) the ability " +
                "won’t trigger at all unless you control a creature with power 5 or greater as your end step " +
                "begins, and (2) the ability will do nothing if you don’t control a creature with power 5 or " +
                "greater by the time it resolves. (It doesn’t have to be the same creature as the one that " +
                "allowed the ability to trigger.) Power-boosting effects that last “until end of turn” " +
                "will still be in effect when this kind of ability triggers and resolves. An ability like this " +
                "will trigger a maximum of once per turn, no matter how many applicable creatures you control."
        )
    }
}
