package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val GaladrielsDismissal = card("Galadriel's Dismissal") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Kicker {2}{W} (You may pay an additional {2}{W} as you cast this spell.)\n" +
        "Target creature phases out. If this spell was kicked, each creature target player controls phases " +
        "out instead. (Treat phased-out creatures and anything attached to them as though they don't exist " +
        "until their controller's next turn.)"

    keywordAbility(KeywordAbility.kicker("{2}{W}"))

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.PhaseOut(creature)
        val player = kickerTarget(Targets.Player)
        kickerEffect = Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Creature.targetPlayerControls(player))) {
            Effects.PhaseOut(it)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "500"
        artist = "Alexander Mokhov"
        imageUri = "https://cards.scryfall.io/normal/front/2/d/2d1c66a7-a39e-4869-80c7-1cec89777e0d.jpg?1783914199"
        ruling("2023-11-03", "Choices made for permanents as they entered the battlefield are remembered when they phase in.")
        ruling("2023-11-03", "Any continuous effects with a \"for as long as\" duration ignore phased-out objects. If ignoring those objects causes the effect's conditions to no longer be met, the duration will expire.")
        ruling("2023-11-03", "As a permanent is phased out, Auras and Equipment attached to it also phase out at the same time. Those Auras and Equipment will phase in at the same time that creature does, and they'll phase in still attached to that permanent.")
        ruling("2023-11-03", "Phased-out permanents are treated as though they don't exist. They can't be the targets of spells or abilities, their static abilities have no effect on the game, their triggered abilities can't trigger, they can't attack or block, and so on.")
        ruling("2023-11-03", "An attacking or blocking creature that phases out is removed from combat.")
        ruling("2023-11-03", "Phasing out doesn't cause any \"leaves the battlefield\" abilities to trigger. Similarly, phasing in won't cause any \"enters the battlefield\" abilities to trigger.")
        ruling("2023-11-03", "Permanents phase back in during their controller's untap step, immediately before that player untaps their permanents. Creatures that phase in this way are able to attack during that turn, and their activated abilities with {T} in their costs can be activated. If a permanent had counters on it when it phased out, it will have those counters when it phases back in.")
        ruling("2024-11-08", "To determine a spell's total cost, start with the mana cost (or an alternative cost if another card's effect allows you to pay one instead), add any cost increases (such as kicker), then apply any cost reductions. The spell's mana value remains unchanged, no matter what the total cost to cast it was.")
        ruling("2024-11-08", "If you put a permanent with a kicker ability onto the battlefield without casting it, you can't kick it.")
        ruling("2024-11-08", "The kicker ability doesn't let you pay a kicker cost more than once.")
        ruling("2024-11-08", "If you copy a kicked spell on the stack, the copy is also kicked. If the copied spell is a permanent spell, the token the copy of that spell becomes when it enters is also kicked.")
        ruling("2024-11-08", "If a card or token enters as a copy of a permanent, the new permanent isn't kicked, even if the original was.")
        ruling("2024-11-08", "If a spell's kicker cost was paid, the spell is \"kicked.\"")
    }
}
