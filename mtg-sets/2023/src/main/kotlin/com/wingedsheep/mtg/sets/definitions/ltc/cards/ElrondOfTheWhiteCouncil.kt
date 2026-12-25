package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttackYou
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ElrondOfTheWhiteCouncil = card("Elrond of the White Council") {
    manaCost = "{3}{G}{U}"
    colorIdentity = "UG"
    typeLine = "Legendary Creature — Elf Noble"
    power = 3
    toughness = 3
    oracleText = "Secret council — When Elrond enters, each player secretly votes for fellowship or aid, then those " +
        "votes are revealed. For each fellowship vote, the voter chooses a creature they control. You gain " +
        "control of each creature chosen this way, and they gain \"This creature can't attack its owner.\" " +
        "Then for each aid vote, put a +1/+1 counter on each creature you control."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val (fellowship, aid) = secretVote("fellowship", "aid")
            val chosen = collectFrom(fellowship.asPlayers) {
                val candidates = gather(GameObjectFilter.Creature.youControl())
                chooseExactly(1, from = candidates, prompt = "Choose a creature to give to Elrond's controller", useTargetingUI = true)
            }
            run(Effects.ForEachInCollection(chosen,
                Effects.GainControl(EffectTarget.IterationEntity) then Effects.GrantStaticAbility(
                    CantAttackYou(protectedPlayer = Player.OwnerOfSource),
                    EffectTarget.IterationEntity, Duration.Permanent
                )
            ))
            run(Effects.ForEachInGroup(GroupFilter.AllCreaturesYouControl) {
                Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, aid.count, it)
            })
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "51"
        artist = "Javier Charro"
        imageUri = "https://cards.scryfall.io/normal/front/4/c/4cdfb792-fe55-4aa0-88df-4296db794bc5.jpg?1783916020"
        ruling("2023-06-16", "Before secret votes are revealed, players may announce how they intend to vote, but they can't reveal what they actually wrote down until all votes are simultaneously revealed. Players can lie about how they intend to vote before the votes are revealed.")
        ruling("2023-06-16", "Abilities that trigger \"whenever players finish voting\" trigger once all players have voted or once all secret votes are revealed, but they won't go on the stack until the current spell or ability finishes resolving.")
        ruling("2023-06-16", "If you control Elrond of the Secret Council's ability, it is usually best to vote for aid. Gaining control of a creature you already control is only occasionally helpful.")
        ruling("2023-06-16", "Each player must vote for one of the available options. They can't abstain.")
        ruling("2023-06-16", "No player votes until the spell or ability resolves. Any responses to that spell or ability must be made without knowing the outcome of the vote.")
        ruling("2023-06-16", "If you have multiple votes, you can vote for fellowship multiple times. If you do, you can choose the same creature each time.")
        ruling("2023-06-16", "The phrase \"the vote is tied\" refers only to when there is more than one choice that received the most votes. For example, if a 5-player vote from among three different choices ends 3 votes to 1 vote to 1 vote, the vote isn't tied.")
        ruling("2023-06-16", "To secretly vote, each player writes down their chosen option without showing it to anyone else. Each player then keeps their vote secret until all players simultaneously reveal their votes.")
        ruling("2023-06-16", "After the votes are revealed, starting with the player whose turn it is and proceeding in turn order, each player who voted fellowship chooses a creature they control for each of their fellowship votes. Then the controller of Elrond of the White Council's ability gains control of those creatures and they gain the listed ability. Finally, that player puts a +1/+1 counter on each creature they control for each aid vote.")
    }
}
