package com.wingedsheep.mtg.sets.definitions.c18.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.OnEnterRun
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val EmissaryOfGrudges = card("Emissary of Grudges") {
    manaCost = "{5}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Efreet"
    power = 6
    toughness = 5
    oracleText = "Flying, haste\n" +
        "As this creature enters, secretly choose an opponent.\n" +
        "Reveal the player you chose: Choose new targets for target spell or ability if it's controlled by " +
        "the chosen player and if it targets you or a permanent you control. Activate only once."

    keywords(Keyword.FLYING, Keyword.HASTE)

    replacementEffect(
        OnEnterRun(Effects.ChooseOpponent(prompt = "Secretly choose an opponent", secret = true))
    )

    activatedAbility {
        cost = Costs.RevealChosenOpponent
        val t = target(TargetFilter.SpellOrAbilityOnStack)
        effect = Effects.If(
            Conditions.All(
                Conditions.PlayerIs(Player.ControllerOf("that spell or ability", t), Player.ChosenOpponent),
                Conditions.TargetMatchesFilter(
                    GameObjectFilter.Any.targetsPlayer(Player.You) or GameObjectFilter.Any.targetsMatching(GameObjectFilter.Permanent.youControl()), t,
                ),
            ),
            Effects.ChangeTriggeringObjectTargets(spell = t),
        )
        restrictions = listOf(ActivationRestriction.Once)
        holdPriority = true
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "20"
        artist = "Stanton Feng"
        imageUri = "https://cards.scryfall.io/normal/front/b/8/b8d3d78d-a18b-4ed2-a076-9893fbba94bc.jpg?1783934337"
        ruling("2018-07-13", "If you didn’t choose an opponent when Emissary of Grudges entered the battlefield, you can’t pay the cost to activate its last ability. This will usually happen because you gained control of another player’s Emissary of Grudges or because a creature already on the battlefield became a copy of Emissary of Grudges.")
        ruling("2018-07-13", "If you have more than one Emissary of Grudges, you may choose a different opponent for each one. Be careful to keep track of which opponent is chosen for each Emissary of Grudges.")
        ruling("2018-07-13", "The activated ability of Emissary of Grudges can affect a spell or ability that has multiple targets, even if some of those targets aren’t you or permanents you control. You can choose new targets as long as at least one of those targets is you or a permanent you control.")
        ruling("2018-07-13", "There are several ways to secretly choose an opponent, including writing that player’s name on a piece of paper that’s kept with Emissary of Grudges.")
        ruling("2018-07-13", "If Emissary of Grudges leaves the battlefield and returns, it’s considered a new object. You may choose a new opponent and you may activate its last ability again.")
    }
}
