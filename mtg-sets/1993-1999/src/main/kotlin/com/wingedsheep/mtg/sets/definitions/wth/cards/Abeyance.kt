package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivatedAbilityScope
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PlayersCantActivateAbilities
import com.wingedsheep.sdk.scripting.references.Player

val Abeyance = card("Abeyance") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Until end of turn, target player can't cast instant or sorcery spells, and that player can't " +
        "activate abilities that aren't mana abilities.\n" +
        "Draw a card."

    spell {
        val player = target(Targets.Player)
        effect = Effects.CantCastSpells(player, spellFilter = GameObjectFilter.InstantOrSorcery) then
            Effects.GrantStaticAbility(
                ability = PlayersCantActivateAbilities(
                    affected = Player.You,
                    abilities = ActivatedAbilityScope.NON_MANA,
                    anyZone = true
                ),
                target = player
            ) then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "1"
        artist = "Thomas Gianni"
        flavorText = "\"I'm too modest a wizard to reveal the full extent of my abilities.\"\n—Ertai, wizard adept"
        imageUri = "https://cards.scryfall.io/normal/front/1/2/125a355d-bfcf-4125-aa6c-35e7dea6f63e.jpg?1783946751"
        ruling("2008-08-01", "This can't be used as a counterspell. It will have no effect on spells which were on the stack when it was cast, nor on those cast in response to it.")
        ruling("2004-10-04", "Abeyance prohibits activated abilities of cards which are not on the battlefield.")
        ruling("2004-10-04", "Abeyance never prevents mana abilities from being activated.")
        ruling("2004-10-04", "Abeyance does not affect abilities which are not activated, such as static abilities and triggered abilities. It also doesn't stop the declaration of attackers or blockers.")
    }
}
