package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Paragon of the Amesha
 * {2}{W}
 * Creature — Human Knight
 * 2/2
 * First strike
 * {W}{U}{B}{R}{G}: Until end of turn, this creature becomes an Angel, gets +3/+3, and gains
 * flying and lifelink.
 *
 * "Becomes an Angel" replaces its creature types (it stops being a Human Knight — second ruling),
 * so it is [Effects.SetCreatureSubtypes] like Warden of the First Tree's, scoped to end of turn.
 */
val ParagonOfTheAmesha = card("Paragon of the Amesha") {
    manaCost = "{2}{W}"
    colorIdentity = "WUBRG"
    typeLine = "Creature — Human Knight"
    power = 2
    toughness = 2
    oracleText = "First strike\n" +
        "{W}{U}{B}{R}{G}: Until end of turn, this creature becomes an Angel, gets +3/+3, and " +
        "gains flying and lifelink."

    keywords(Keyword.FIRST_STRIKE)

    activatedAbility {
        cost = Costs.Mana("{W}{U}{B}{R}{G}")
        effect = Effects.SetCreatureSubtypes(
            subtypes = setOf(Subtype.ANGEL.value),
            target = EffectTarget.Self,
            duration = Duration.EndOfTurn,
        ) then
            Effects.ModifyStats(3, 3, EffectTarget.Self) then
            Effects.GrantKeyword(Keyword.FLYING, EffectTarget.Self) then
            Effects.GrantKeyword(Keyword.LIFELINK, EffectTarget.Self)
        description = "Until end of turn, this creature becomes an Angel, gets +3/+3, and " +
            "gains flying and lifelink."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "14"
        artist = "Chris Rahn"
        flavorText = "\"Let my lance sing with the voices of angels and the heathen cower before " +
            "my shield, for I will teach this land the meaning of honor.\""
        imageUri = "https://cards.scryfall.io/normal/front/d/2/d21c4772-fa03-4b71-a95e-1ad8466d25da.jpg?1783942491"

        ruling(
            "2009-10-01",
            "You can activate Paragon of the Amesha's ability more than once during a turn. The " +
                "second time it resolves, it will get another +3/+3 and gain another instance of " +
                "lifelink. However, multiple instances of lifelink on the same creature are " +
                "redundant so you won't gain extra life from the new one.",
        )
        ruling(
            "2009-02-01",
            "When Paragon of the Amesha's activated ability resolves, Paragon of the Amesha will " +
                "gain flying and lifelink in addition to its other abilities. However, becoming an " +
                "Angel will make it lose all other creature types. It will no longer be a Human " +
                "or a Knight.",
        )
        ruling(
            "2009-02-01",
            "If Paragon of the Amesha gains flying after blockers have been declared, it won't " +
                "cause those blocks to change.",
        )
    }
}
