package com.wingedsheep.mtg.sets.definitions.m12.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetPlayer

/**
 * Scrambleverse — Magic 2012 #153
 * {6}{R}{R} · Sorcery
 *
 * One random player per nonland permanent (`forEachInGroupCollecting` over a snapshot of the
 * nonland permanents, each visit drawing a player with `selectTarget(atRandom = true)` — a
 * non-targeting choice, so hexproof and shroud don't matter), who then gains control of that
 * permanent; every scrambled permanent is then untapped together. The draws are independent of
 * the control changes and no player acts mid-resolution, so handing each permanent over right
 * after its draw lands on the same board as drawing them all first. A permanent that draws its
 * current controller simply stays put (and is still untapped).
 */
val Scrambleverse = card("Scrambleverse") {
    manaCost = "{6}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "For each nonland permanent, choose a player at random. Then each player gains control " +
        "of each permanent for which they were chosen. Untap those permanents."

    spell {
        effect = Effects.Pipeline {
            val (scrambled) = forEachInGroupCollecting(GroupFilter(GameObjectFilter.NonlandPermanent)) {
                val player = selectTarget(
                    TargetPlayer(descriptionOverride = "a player"),
                    nonTargeting = true,
                    atRandom = true
                )
                run(Effects.GiveControl(EffectTarget.IterationEntity, player.asTarget))
                listOf(storeEntity())
            }
            run(Effects.TapCollection(scrambled, tap = false))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "153"
        artist = "Dan Murayama Scott"
        flavorText = "Sometimes a little chaos is in order."
        imageUri = "https://cards.scryfall.io/normal/front/2/b/2b61fa9d-3f69-4632-be0e-09924ca88501.jpg?1783941065"
        ruling("2011-09-22", "Once Scrambleverse starts to resolve, no player may respond until it has finished resolving. For example, you can’t wait to see who will control a creature before deciding whether or not to activate one of its abilities.")
        ruling("2011-09-22", "For each nonland permanent, any player may be randomly chosen, including the permanent’s current controller.")
        ruling("2011-09-22", "All of the control-change effects happen at the same time.")
        ruling("2011-09-22", "Each nonland permanent will untap, no matter which player was randomly chosen to gain control of it.")
    }
}
