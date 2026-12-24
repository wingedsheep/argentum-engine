package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Thornscape Battlemage — Planeshift #94
 * {2}{G} · Creature — Elf Wizard · 2/2
 *
 * Kicker {R} and/or {W} (You may pay an additional {R} and/or {W} as you cast this spell.)
 * When this creature enters, if it was kicked with its {R} kicker, it deals 2 damage to any target.
 * When this creature enters, if it was kicked with its {W} kicker, destroy target artifact.
 */
val ThornscapeBattlemage = card("Thornscape Battlemage") {
    manaCost = "{2}{G}"
    colorIdentity = "WRG"
    typeLine = "Creature — Elf Wizard"
    power = 2
    toughness = 2
    oracleText = "Kicker {R} and/or {W} (You may pay an additional {R} and/or {W} as you cast this spell.)\n" +
        "When this creature enters, if it was kicked with its {R} kicker, it deals 2 damage to any " +
        "target.\n" +
        "When this creature enters, if it was kicked with its {W} kicker, destroy target artifact."

    keywordAbility(KeywordAbility.kicker("{R}"))
    keywordAbility(KeywordAbility.kicker("{W}"))

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.WasKickedWithFirstKicker
        val any = target(Targets.Any)
        effect = Effects.DealDamage(2, any)
    }

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.WasKickedWithSecondKicker
        val artifact = target(TargetFilter.Artifact)
        effect = Effects.Destroy(artifact)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "94"
        artist = "Matt Cavotta"
        imageUri = "https://cards.scryfall.io/normal/front/1/3/13f24f89-3996-4740-a6c9-d26b8869554b.jpg?1783945610"
        ruling(
            "2024-11-08",
            "If a spell's kicker cost was paid, the spell is \"kicked.\""
        )
        ruling(
            "2024-11-08",
            "The kicker ability doesn't let you pay a kicker cost more than once."
        )
        ruling(
            "2024-11-08",
            "If you put a permanent with a kicker ability onto the battlefield without casting it, you can't " +
                "kick it."
        )
        ruling(
            "2024-11-08",
            "If you copy a kicked spell on the stack, the copy is also kicked. If the copied spell is a " +
                "permanent spell, the token the copy of that spell becomes when it enters is also kicked."
        )
        ruling(
            "2024-11-08",
            "If a card or token enters as a copy of a permanent, the new permanent isn't kicked, even if the " +
                "original was."
        )
        ruling(
            "2024-11-08",
            "To determine a spell's total cost, start with the mana cost (or an alternative cost if another " +
                "card's effect allows you to pay one instead), add any cost increases (such as kicker), then " +
                "apply any cost reductions. The spell's mana value remains unchanged, no matter what the total " +
                "cost to cast it was."
        )
        ruling(
            "2017-03-14",
            "Kicker costs don't change a spell's mana cost or mana value."
        )
        ruling(
            "2017-03-14",
            "You choose whether to kick a spell as you cast it, and you pay that much along with the spell's " +
                "mana cost at the same time. Kicking a spell is always optional."
        )
        ruling(
            "2017-03-14",
            "You can pay any particular kicker cost only once. You can't pay it multiple times to get " +
                "multiples of either triggered ability."
        )
        ruling(
            "2017-03-14",
            "If Thornscape Battlemage is put onto the battlefield as the result of a spell or ability, " +
                "there's no opportunity to kick it."
        )
    }
}
