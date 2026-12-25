package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.AttackAssignment
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val MidnightCrusaderShuttle = card("Midnight Crusader Shuttle") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact — Vehicle"
    power = 3
    toughness = 4
    oracleText = "Midnight Entity — Whenever this Vehicle attacks, defending player faces a villainous choice — " +
        "That player sacrifices a creature of their choice, or you gain control of a creature of your " +
        "choice that player controls until end of turn. If you gain control of a creature this way, tap " +
        "it, and it's attacking that player.\n" +
        "Crew 2"

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.VillainousChoice(
            listOf(
                EffectChoice("Sacrifice a creature", Effects.Sacrifice(GameObjectFilter.Creature, 1, EffectTarget.PlayerRef(Player.DefendingPlayer))),
                EffectChoice("The attacker takes one of your creatures until end of turn", Effects.Pipeline {
                    val creature = selectTarget(
                        TargetObject(filter = TargetFilter.Creature.defendingPlayerControls()),
                        nonTargeting = true,
                        prompt = "Choose a creature to join the attack"
                    )
                    ifNotEmpty(creature) {
                        run(Effects.IfYouDo(
                            Effects.GainControl(creature.asTarget, Duration.EndOfTurn),
                            Effects.Tap(creature.asTarget) then
                                Effects.ReselectAttackDefender(creature.asTarget, AttackAssignment.JOIN_AGAINST_DEFENDING_PLAYER),
                            successCriterion = SuccessCriterion.ControlChanged
                        ))
                    }
                })
            ),
            player = EffectTarget.PlayerRef(Player.DefendingPlayer)
        )
    }

    keywordAbility(KeywordAbility.crew(2))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "179"
        artist = "Evan Shipard"
        imageUri = "https://cards.scryfall.io/normal/front/0/a/0a8dcf01-8e2c-439c-81c4-650dd01ecb65.jpg?1783914615"
        ruling("2023-10-13", "If a spell or ability requires multiple players to face a villainous choice, the result is a little different from other effects in Magic. In that case, the first player in turn order makes their choice and the action for that choice is performed before the next player makes their choice. Then each of the remaining players repeat this process in turn order.")
        ruling("2023-10-13", "A player facing a villainous choice can always choose either option, even if one or both of the options are impossible. For example, if one of the options is to sacrifice a creature, a player who controls no creatures can still choose that option.")
        ruling("2023-10-13", "When a player faces a villainous choice, they first choose one of the two options, then all actions in the chosen option are performed.")
        ruling("2023-10-13", "When a creature becomes attacking this way, it wasn't declared as an attacker, so triggered abilities that trigger when a creature attacks won't trigger. Similar, all restrictions or costs to attack are ignored. For example, if the chosen creature has defender, it could still end up being an attacking creature this way.")
    }
}
