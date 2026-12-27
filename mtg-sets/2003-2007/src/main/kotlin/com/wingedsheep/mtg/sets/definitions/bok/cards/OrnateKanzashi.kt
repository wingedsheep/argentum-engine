package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource

val OrnateKanzashi = card("Ornate Kanzashi") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{2}, {T}: Target opponent exiles the top card of their library. You may play that card this turn."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap)
        val t = target(Targets.Opponent)
        effect = Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(DynamicAmounts.fixed(1), t.asPlayer))
            exile(top, t.asPlayer)
            run(Effects.GrantMayPlayFromExile(top))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "157"
        artist = "Heather Hudson"
        flavorText = "Masako was privy to a great many of Konda's deepest secrets, and her hair was always perfect."
        imageUri = "https://cards.scryfall.io/normal/front/b/a/baeb4c10-59cb-4bc1-b824-6ec8edd6f45e.jpg?1783944177"
        ruling("2005-02-01", "Cards exiled by Ornate Kanzashi’s ability are exiled face up.")
        ruling("2005-02-01", "You must pay all costs to play cards exiled by Ornate Kanzashi.")
        ruling("2005-02-01", "You can’t play cards you exiled with Ornate Kanzashi on previous turns.")
        ruling("2005-02-01", "Normal restrictions apply to cards exiled by Ornate Kanzashi (you can’t cast an instant unless you have priority, etc.).")
        ruling("2005-02-01", "Cards exiled by Ornate Kanzashi’s ability stay exiled even if the Kanzashi leaves the battlefield.")
    }
}
