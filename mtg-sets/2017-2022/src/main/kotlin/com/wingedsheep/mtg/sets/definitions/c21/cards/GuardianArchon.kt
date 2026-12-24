package com.wingedsheep.mtg.sets.definitions.c21.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.OnEnterRun
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GuardianArchon = card("Guardian Archon") {
    manaCost = "{4}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Archon"
    power = 5
    toughness = 5
    oracleText = "Flying\n" +
        "As this creature enters, secretly choose an opponent.\n" +
        "Reveal the player you chose: You and target permanent you control each gain protection from the " +
        "chosen player until end of turn. Activate only once."

    keywords(Keyword.FLYING)

    replacementEffect(
        OnEnterRun(Effects.ChooseOpponent(prompt = "Secretly choose an opponent", secret = true))
    )

    activatedAbility {
        cost = Costs.RevealChosenOpponent
        val t = target(TargetFilter.Permanent.youControl())
        val chosen = EffectTarget.PlayerRef(Player.ChosenOpponent)
        effect = Effects.GrantProtectionFromPlayer(chosen, duration = Duration.EndOfTurn) then
            Effects.GrantProtectionFromPlayer(chosen, t, Duration.EndOfTurn)
        restrictions = listOf(ActivationRestriction.Once)
        description = "Reveal the player you chose: You and target permanent you control each gain protection " +
            "from the chosen player until end of turn."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "17"
        artist = "Scott M. Fischer"
        imageUri = "https://cards.scryfall.io/normal/front/6/1/6168ca14-b8d6-4149-bc61-dc1965d2f5b4.jpg?1783927608"
        ruling("2021-04-16", "In a two-player game, the chosen player won’t be much of a secret.")
        ruling("2021-04-16", "If you control more than one Guardian Archon, you may choose a different opponent for each one. Be careful to keep track of which opponent is chosen for each Guardian Archon.")
        ruling("2021-04-16", "Protection from a player means all of the following: (1) Neither you nor the target permanent can be the target of spells or abilities controlled by the chosen player. (2) Neither you nor the target permanent can be enchanted or equipped by any Auras or Equipment controlled by the chosen players. (Okay, Fortifications too, if the target permanent is a land.) (3) If the target permanent is a creature, it can’t be blocked by creatures controlled by the chosen player. (4) All damage that would be dealt to you or the target permanent by sources controlled by the chosen player is prevented. The same is true for sources owned by the chosen player that don’t have controllers.")
        ruling("2021-04-16", "If you didn’t choose an opponent as Guardian Archon entered the battlefield, you can’t pay the cost to activate the last ability. This will usually happen because you gained control of another player’s Guardian Archon or because a creature already on the battlefield became a copy of Guardian Archon.")
        ruling("2021-04-16", "If Guardian Archon leaves the battlefield and returns, it’s considered a new object. You may choose a new opponent and you may activate its last ability again.")
        ruling("2021-04-16", "There are several ways to secretly choose an opponent. Perhaps the most popular way is to write the chosen player’s name on a piece of paper that is kept with Guardian Archon.")
    }
}
