package com.wingedsheep.mtg.sets.definitions.cns.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SplitDecision = card("Split Decision") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Will of the council — Choose target instant or sorcery spell. Starting with you, each player votes for denial or duplication. If denial gets more votes, counter the spell. If duplication gets more votes or the vote is tied, copy the spell. You may choose new targets for the copy."

    spell {
        val t = target(TargetFilter.InstantOrSorcerySpellOnStack)
        effect = Effects.Pipeline {
            val (denial, duplication) = vote("denial", "duplication")
            run(Effects.If(
                Conditions.CompareAmounts(denial.amount, ComparisonOperator.GT, duplication.amount),
                Effects.CounterSpell(),
                Effects.CopyTargetSpell(t)
            ))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "25"
        artist = "Robbie Trevino"
        imageUri = "https://cards.scryfall.io/normal/front/8/3/83ed7ebe-48be-4e6e-a293-b81484f85142.jpg?1783939376"
        ruling("2014-05-29", "The phrase \"the vote is tied\" refers only to when there is more than one choice that received the most votes. For example, if a 5-player vote from among three different choices ends 3 votes to 1 vote to 1 vote, the vote isn't tied.")
        ruling("2014-05-29", "Because the votes are cast in turn order, each player will know the votes of players who voted beforehand.")
        ruling("2014-05-29", "Players can't do anything after they finish voting but before the spell or ability that included the vote finishes resolving.")
        ruling("2014-05-29", "If the spell being copied is modal (that is, it says \"Choose one —\" or the like), the copy will have the same mode. You can't choose a different one.")
        ruling("2014-05-29", "Effects based on any additional costs that were paid for the original spell will be copied as though those same costs were paid for the copy. For example, if a player exiles three cards from their graveyard to cast Skeletal Scrying, and you copy it, the copy will also cause you to draw three cards and lose 3 life (but you won't exile any cards from your graveyard).")
        ruling("2014-05-29", "You must vote for one of the available options. You can't abstain.")
        ruling("2014-05-29", "No player votes until the spell or ability resolves. Any responses to that spell or ability must be made without knowing the outcome of the vote.")
        ruling("2014-05-29", "If duplication gets more votes, Split Decision creates a copy of the spell. You control the copy. That copy is created on the stack, so it's not \"cast.\" Abilities that trigger when a player casts a spell won't trigger. The copy will resolve like a normal spell, after players get a chance to cast spells and activate abilities.")
        ruling("2014-05-29", "If the spell being copied has an X whose value was determined as it was cast (like Skeletal Scrying has), the copy will have the same value of X.")
        ruling("2014-05-29", "The copy will have the same targets as the spell it's copying unless you choose new ones. You may change any number of the targets, including all of them or none of them. If, for one of the targets, you can't choose a new legal target, then it remains unchanged (even if the current target is illegal).")
    }
}
