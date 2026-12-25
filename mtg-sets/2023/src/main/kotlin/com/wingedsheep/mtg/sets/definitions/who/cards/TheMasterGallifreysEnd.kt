package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetOpponent

val TheMasterGallifreysEnd = card("The Master, Gallifrey's End") {
    manaCost = "{2}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Legendary Creature — Time Lord Rogue"
    power = 4
    toughness = 3
    oracleText = "Make Them Pay — Whenever a nontoken artifact creature you control dies, you may exile it. If you " +
        "do, choose an opponent with the most life among your opponents. That player faces a villainous " +
        "choice — They lose 4 life, or you create a token that's a copy of that card."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.ArtifactCreature.youControl().nontoken()).dies()
        effect = Effects.May(
            Effects.IfYouDo(
                Effects.Move(EffectTarget.TriggeringEntity, Zone.EXILE, fromZone = Zone.GRAVEYARD),
                Effects.Pipeline {
                    val opponent = selectTarget(
                        TargetOpponent(restriction = Conditions.CompareAmounts(
                            DynamicAmounts.lifeTotal(Player.Candidate),
                            ComparisonOperator.EQ,
                            DynamicAmounts.greatestAmongPlayers(DynamicAmounts.lifeTotal(Player.You), Player.EachOpponent)
                        )),
                        nonTargeting = true
                    )
                    run(Effects.VillainousChoice(listOf(
            EffectChoice("Lose 4 life", Effects.LoseLife(4, opponent.asTarget)),
            EffectChoice("Allow a token copy", Effects.CreateTokenCopyOfTarget(EffectTarget.TriggeringEntity))
        ), player = opponent.asTarget))
                },
                successCriterion = SuccessCriterion.Performed(SuccessCriterion.Action.EXILED)
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "144"
        artist = "Alexander Mokhov"
        flavorText = "\"A perfect army, right? Right? Oh, come in, my pretties!\""
        imageUri = "https://cards.scryfall.io/normal/front/7/e/7efb5dd0-abc4-4741-9d90-d8d93b03cf21.jpg?1783914627"
        ruling("2023-10-13", "When a player faces a villainous choice, they first choose one of the two options, then all actions in the chosen option are performed.")
        ruling("2023-10-13", "If an effect instructs you to choose a creature type, you may choose Time Lord.")
        ruling("2023-10-13", "Unlike other creature types in Magic that are each only one word, the two words \"Time Lord\" represent a single creature subtype. Time Lord is the only two-word creature type.")
        ruling("2023-10-13", "If a spell or ability requires multiple players to face a villainous choice, the result is a little different from other effects in Magic. In that case, the first player in turn order makes their choice and the action for that choice is performed before the next player makes their choice. Then each of the remaining players repeat this process in turn order.")
        ruling("2023-10-13", "A player facing a villainous choice can always choose either option, even if one or both of the options are impossible. For example, if one of the options is to sacrifice a creature, a player who controls no creatures can still choose that option.")
        ruling("2023-10-13", "Neither \"Time\" nor \"Lord\" are creature types. Some older cards were printed with the subtype \"Lord,\" but all of those cards have updated Oracle card text that removed that type.")
    }
}
