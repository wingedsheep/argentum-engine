package com.wingedsheep.mtg.sets.definitions.c17.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TerritorialHellkite = card("Territorial Hellkite") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Dragon"
    power = 6
    toughness = 5
    oracleText = "Flying, haste\n" +
        "At the beginning of combat on your turn, choose an opponent at random that this creature didn't " +
        "attack during your last combat. This creature attacks that player this combat if able. If you " +
        "can't choose an opponent this way, tap this creature."

    keywords(Keyword.FLYING, Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        effect = Effects.Pipeline {
            val eligible = filter(
                Player.EachOpponent,
                Conditions.Not(Conditions.SourceAttackedDuringLastCombat(Player.You, Player.ControllerOfSource)),
            )
            val opponent = chooseRandom(1, eligible)
            ifNotEmpty(opponent) {
                run(Effects.MarkMustAttackThisCombat(EffectTarget.Self, opponent.asTarget))
            } orElse {
                run(Effects.Tap(EffectTarget.Self))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "29"
        artist = "Jonas De Ro"
        imageUri = "https://cards.scryfall.io/normal/front/3/c/3c44e5c2-fddb-47cb-825f-c57b49f181ba.jpg?1783935942"
        ruling("2017-08-25", "If Territorial Hellkite can't attack the chosen player, it's free to attack any other player or planeswalker or to not attack. If there's a cost associated with attacking the chosen player, it's free to attack any other player or planeswalker or to not attack. But if there's a cost associated with Territorial Hellkite attacking at all, Territorial Hellkite has to attack the chosen player or not attack.")
        ruling("2017-08-25", "If Territorial Hellkite didn't attack during your last combat, most likely because it was tapped or you didn't control it at that time, then any opponent can be chosen at random.")
        ruling("2017-08-25", "Players may cast spells and activate abilities after a player is chosen at random for Territorial Hellkite but before it attacks that player.")
        ruling("2017-08-25", "If a player can't be attacked, that player can still be chosen at random.")
        ruling("2017-08-25", "Territorial Hellkite must attack the chosen player if able, not a planeswalker that player controls.")
    }
}
