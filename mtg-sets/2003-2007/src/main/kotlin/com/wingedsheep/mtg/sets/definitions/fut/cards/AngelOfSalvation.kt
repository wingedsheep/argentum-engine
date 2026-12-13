package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.AnyTarget

/**
 * Angel of Salvation — Future Sight #1 (canonical printing)
 * {6}{W}{W} · Creature — Angel · 5/5
 *
 * Flash; convoke
 * Flying
 * When this creature enters, prevent the next 5 damage that would be dealt this turn to any number
 * of targets, divided as you choose.
 *
 * Each target must be assigned at least 1, so "any number" caps at five.
 */
val AngelOfSalvation = card("Angel of Salvation") {
    manaCost = "{6}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Angel"
    oracleText = "Flash; convoke (Your creatures can help cast this spell. Each creature you tap while casting this " +
        "spell pays for {1} or one mana of that creature's color.)\n" +
        "Flying\n" +
        "When this creature enters, prevent the next 5 damage that would be dealt this turn to any number of targets, " +
        "divided as you choose."
    power = 5
    toughness = 5

    keywords(Keyword.FLASH, Keyword.CONVOKE, Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        target = AnyTarget(count = 5, minCount = 0, optional = true)
        effect = Effects.PreventDamage(amount = DynamicAmounts.fixed(5), dividedAmongTargets = true)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "1"
        artist = "D. Alexander Gregory"
        imageUri = "https://cards.scryfall.io/normal/front/2/b/2bf69645-d1f1-4836-bdc3-76874abcfd5f.jpg?1783943131"
        ruling(
            "2021-03-19",
            "You divide the prevention effects as Angel of Salvation's triggered ability is put onto the stack, not as " +
                "it resolves. Each target must be assigned at least 1 prevention \"shield.\" You can't choose more than " +
                "five targets and assign none to a target.",
        )
        ruling(
            "2021-03-19",
            "If some of the targets become illegal for Angel of Salvation's ability, the original division of prevention " +
                "effects still applies, but the effects that would have been created for illegal targets aren't created at all.",
        )
        ruling(
            "2021-03-19",
            "If multiple sources would deal damage to an affected target at once, that target or that target's controller " +
                "chooses which source's damage to prevent for each \"shield.\"",
        )
    }
}
