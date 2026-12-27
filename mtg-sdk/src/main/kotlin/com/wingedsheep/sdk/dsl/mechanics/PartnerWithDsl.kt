package com.wingedsheep.sdk.dsl

import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.SearchDestination

/**
 * Both halves of "partner with" (CR 702.124j). The target player chooses whether to search
 * their own library, even when someone else controls the entering creature.
 */
fun CardBuilder.partnerWith(partner: String) {
    keywordAbility(KeywordAbility.partnerWith(partner))

    triggeredAbility {
        trigger = Triggers.self.enters()
        val player = target(Targets.Player)
        effect = Effects.ForEachPlayer(
            player.asPlayer,
            listOf(
                Effects.May(
                    Patterns.Library.searchLibrary(
                        filter = GameObjectFilter.Any.named(partner),
                        count = 1,
                        destination = SearchDestination.HAND,
                        reveal = true,
                        shuffleAfter = true
                    )
                )
            )
        )
    }
}
