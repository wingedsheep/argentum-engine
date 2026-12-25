package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.unearth
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val SkorpekhLord = card("Skorpekh Lord") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Artifact Creature — Necron Noble"
    power = 3
    toughness = 2
    oracleText = "Menace\n" +
        "Command Protocols — Other artifact creatures you control get +1/+0 and have menace.\n" +
        "Unearth {2}{B} ({2}{B}: Return this card from your graveyard to the battlefield. It gains haste. " +
        "Exile it at the beginning of the next end step or if it would leave the battlefield. Unearth only " +
        "as a sorcery.)"

    keywords(Keyword.MENACE)

    staticAbility {
        ability = ModifyStats(1, 0, GroupFilter(GameObjectFilter.ArtifactCreature.youControl(), excludeSelf = true))
    }

    staticAbility {
        ability = GrantKeyword(Keyword.MENACE, GroupFilter(GameObjectFilter.ArtifactCreature.youControl(), excludeSelf = true))
    }

    unearth("{2}{B}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "58★"
        artist = "Adrián Rodríguez Pérez"
        imageUri = "https://cards.scryfall.io/normal/front/a/b/ab2f2c6b-335f-4c95-9ef2-02f7b3efc7b7.jpg?1783920906"
        ruling("2022-10-07", "Unearth grants haste to the permanent that's returned to the battlefield. However, neither of the \"exile\" abilities is granted to that permanent. If that creature loses all its abilities, it will still be exiled at the beginning of the end step, and if it would leave the battlefield, it is still exiled instead.")
        ruling("2022-10-07", "If you activate a card's unearth ability but that card is removed from your graveyard before the ability resolves, that unearth ability will resolve and do nothing.")
        ruling("2022-10-07", "Activating a permanent card's unearth ability isn't the same as casting it as a spell. The unearth ability is put on the stack, but the card is not. Spells and abilities that interact with activated abilities (such as Stifle) will interact with unearth, but spells and abilities that interact with spells (such as Cancel) will not.")
        ruling("2022-10-07", "If a permanent returned to the battlefield by an unearth ability would leave it for any reason, it's exiled instead—unless the spell or ability that's causing it to leave the battlefield is actually trying to exile it. In that case, the spell or ability succeeds at exiling the permanent. If the spell or ability later returns the card to the battlefield, it will return as a new object with no relation to its previous existence. The unearth effect will no longer apply to it.")
        ruling("2022-10-07", "At the beginning of the end step, a permanent returned to the battlefield with unearth is exiled. This is a delayed triggered ability, and it can be countered by effects that counter triggered abilities. If the ability is countered, the permanent will stay on the battlefield and the delayed trigger won't trigger again. However, the replacement effect will still exile it if it eventually leaves the battlefield.")
    }
}
