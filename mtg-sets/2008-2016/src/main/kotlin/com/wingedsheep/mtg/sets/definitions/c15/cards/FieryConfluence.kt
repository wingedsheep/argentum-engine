package com.wingedsheep.mtg.sets.definitions.c15.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FieryConfluence = card("Fiery Confluence") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Choose three. You may choose the same mode more than once.\n" +
        "• Fiery Confluence deals 1 damage to each creature.\n" +
        "• Fiery Confluence deals 2 damage to each opponent.\n" +
        "• Destroy target artifact."

    spell {
        modal(chooseCount = 3, allowRepeat = true) {
            mode("Fiery Confluence deals 1 damage to each creature") {
                effect = Patterns.Group.dealDamageToAll(1, GroupFilter.AllCreatures)
            }
            mode("Fiery Confluence deals 2 damage to each opponent") {
                effect = Effects.DealDamage(2, EffectTarget.PlayerRef(Player.EachOpponent))
            }
            mode("Destroy target artifact") {
                effect = Effects.Destroy(target(TargetFilter.Artifact))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "26"
        artist = "Kieran Yanner"
        imageUri = "https://cards.scryfall.io/normal/front/7/b/7b61c9bc-16e8-417f-99e7-8bd83d4666c5.jpg?1783938111"
        ruling("2015-11-04", "If all targets for the chosen modes become illegal before the Confluence resolves, the spell won't resolve and none of its effects will happen. If at least one target is still legal, the spell will resolve but will have no effect on any illegal targets.")
        ruling("2015-11-04", "If a Confluence is copied, the effect that creates the copy will usually allow you to choose new targets, but you can't choose new modes.")
        ruling("2015-11-04", "No player can cast spells or activate abilities in between the modes of a resolving spell.")
        ruling("2015-11-04", "If the first or second modes are chosen multiple times, each of those modes represents a separate damage-dealing event. For example, if your opponent casts Fiery Confluence choosing the second mode three times, and you control Guardian Seraph (a creature with the ability \"If a source an opponent controls would deal damage to you, prevent 1 of that damage\"), you'll be dealt a total of 3 damage.")
        ruling("2015-11-04", "If a mode requires a target, you can select that mode only if there's a legal target available. Ignore the targeting requirements for modes you don't choose. Each time you select that mode, you can choose a different target, or you can choose the same target.")
        ruling("2015-11-04", "You choose the modes as you cast the spell. Once modes are chosen, they can't be changed.")
        ruling("2015-11-04", "No matter which combination of modes you choose, you always follow the instructions of a Confluence in the order they are written. If the same mode is chosen more than once, you choose their relative order as you cast the spell.")
    }
}
