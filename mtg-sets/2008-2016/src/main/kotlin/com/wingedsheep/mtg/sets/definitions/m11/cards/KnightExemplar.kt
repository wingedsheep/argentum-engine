package com.wingedsheep.mtg.sets.definitions.m11.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Knight Exemplar — Magic 2011 #20
 * {1}{W}{W} · Creature — Human Knight · 2 / 2
 *
 * First strike
 * Other Knight creatures you control get +1/+1 and have indestructible.
 *
 * The Stromkirk Captain lord shape. A wipe that destroys the Exemplar too still spares the other
 * Knights: "destroy all" reads indestructibility off the board before the wipe (2010-08-15 ruling).
 */
val KnightExemplar = card("Knight Exemplar") {
    manaCost = "{1}{W}{W}"
    typeLine = "Creature — Human Knight"
    oracleText = "First strike (This creature deals combat damage before creatures without first strike.)\n" +
        "Other Knight creatures you control get +1/+1 and have indestructible. " +
        "(Damage and effects that say \"destroy\" don't destroy them.)"
    power = 2
    toughness = 2

    keywords(Keyword.FIRST_STRIKE)

    staticAbility {
        ability = ModifyStats(
            powerBonus = 1,
            toughnessBonus = 1,
            filter = GroupFilter(
                GameObjectFilter.Creature.withSubtype(Subtype.KNIGHT).youControl(),
                excludeSelf = true
            )
        )
    }

    staticAbility {
        ability = GrantKeyword(
            Keyword.INDESTRUCTIBLE,
            GroupFilter(
                GameObjectFilter.Creature.withSubtype(Subtype.KNIGHT).youControl(),
                excludeSelf = true
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "20"
        artist = "Jason Chan"
        imageUri = "https://cards.scryfall.io/normal/front/2/d/2d7da2c3-95d7-464f-af3d-fd891fd148f1.jpg?1783941834"
        ruling("2010-08-15", "If an effect would simultaneously destroy Knight Exemplar and another Knight creature you control, only Knight Exemplar is destroyed.")
        ruling("2013-07-01", "If another Knight creature you control is dealt lethal damage, the creature isn't destroyed, but the damage remains marked on it. If, at some point later in that turn, you no longer control Knight Exemplar or it loses its abilities, the other Knight creature will lose indestructible and will be destroyed.")
        ruling("2013-07-01", "If you control two Knight Exemplars, each one causes the other to get +1/+1 and have indestructible.")
    }
}
