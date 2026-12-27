package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.unearth
import com.wingedsheep.sdk.dsl.unearthAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val DregscapeSliver = card("Dregscape Sliver") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Sliver"
    power = 2
    toughness = 2
    oracleText = "Each Sliver creature card in your graveyard has unearth {2}.\n" +
        "Unearth {2} ({2}: Return this card from your graveyard to the battlefield. It gains haste. Exile it at the beginning of the next end step or if it would leave the battlefield. Unearth only as a sorcery.)"

    unearth("{2}")

    staticAbility {
        ability = GrantActivatedAbility(
            ability = unearthAbility(ManaCost.parse("{2}")),
            filter = GroupFilter(GameObjectFilter.Creature.withSubtype("Sliver").ownedByYou()),
            recipientZone = Zone.GRAVEYARD
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "88"
        artist = "Zack Stella"
        imageUri = "https://cards.scryfall.io/normal/front/4/a/4a835b7e-cd63-486d-8b58-2f443f686e32.jpg?1783933129"
        ruling("2019-06-14", "Activating a creature card’s unearth ability isn’t the same as casting the creature spell. The unearth ability is put on the stack, but the creature card is not. Spells and abilities that interact with activated abilities (such as Stifle) will interact with unearth, but spells and abilities that interact with spells (such as Cancel) will not.")
        ruling("2019-06-14", "If a creature returned to the battlefield by the unearth ability would leave it for any reason, it’s exiled instead—unless the spell or ability that’s causing the creature to leave the battlefield is actually trying to exile it. In that case, the spell or ability succeeds at exiling the creature. If the spell or ability later returns the creature card to the battlefield (as Astral Drift might, for example), the creature card will return as a new object with no relation to its previous existence. The unearth effect will no longer apply to it.")
        ruling("2019-06-14", "Dregscape Sliver grants the unearth ability to other Sliver cards only while it’s on the battlefield.")
    }
}
