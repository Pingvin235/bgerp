package ru.bgcrm.plugin.bgbilling.proto.dao;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.bgerp.app.exception.BGMessageException;
import org.bgerp.model.base.IdTitle;

import com.fasterxml.jackson.databind.JsonNode;

import ru.bgcrm.model.Pair;
import ru.bgcrm.model.user.User;
import ru.bgcrm.plugin.bgbilling.RequestJsonRpc;
import ru.bgcrm.plugin.bgbilling.dao.BillingDAO;
import ru.bgcrm.plugin.bgbilling.proto.model.UnsupportedBillingVersion;
import ru.bgcrm.util.Utils;

public class CashCheckDAO extends BillingDAO {
    public static final String MODULE = "ru.bitel.bgbilling.plugins.cashcheck";

    public CashCheckDAO(User user, String billingId) {
        super(user, billingId);
    }

    public Pair<String, String> printCheck(int registratorId, int paymentId, String summa, String pswd) throws BGMessageException {
        if (dbInfo.versionCompare("6.1") >= 0) {
            if (Utils.notBlankString(pswd) && registratorId > 0) {
                RequestJsonRpc req = new RequestJsonRpc(MODULE, "CashcheckService", "bindPrinter");
                req.setParam("registratorId", registratorId);
                req.setParam("password", pswd);

                transferData.postData(req, user);
            }

            RequestJsonRpc req = new RequestJsonRpc(MODULE, "CashcheckService", "printCheck");
            req.setParam("paymentIds", Collections.singleton(paymentId));
            req.setParam("summa", summa);

            JsonNode result = transferData.postDataReturn(req, user);

            return new Pair<>(result.path("summa").textValue(), result.path("submit").textValue());
        } else {
            throw new UnsupportedBillingVersion("до 6.1");
        }
    }

    /**
     * Returns a list of registrators with the selected one first
     * @return the registrator list
     */
    public List<IdTitle> getRegistratorList() {
        List<IdTitle> registratorList = new ArrayList<>();

        int selectedRegistratorId = 0;

        if (dbInfo.versionCompare("6.1") >= 0) {
            RequestJsonRpc req = new RequestJsonRpc(MODULE, "CashcheckService", "registratorList");

            JsonNode result = transferData.postDataReturn(req, user);

            selectedRegistratorId = result.path("registratorId").intValue();
            List<IdTitle> list = readJsonValue(result.path("list"), List.class, IdTitle.class);
            for (IdTitle registrator : list) {
                if (registrator.getId() == selectedRegistratorId) {
                    registratorList.add(0, registrator);
                } else {
                    registratorList.add(registrator);
                }
            }
        } else {
            throw new UnsupportedBillingVersion("до 6.1");
        }

        if (selectedRegistratorId == 0) {
            registratorList.add(0, new IdTitle(0, "~ не выбран ~"));
        }

        return registratorList;
    }

    public IdTitle getCurrentPrinter() {
        if (dbInfo.versionCompare("6.1") >= 0) {
            RequestJsonRpc req = new RequestJsonRpc(MODULE, "CashcheckService", "getCurrentPrinter");

            JsonNode result = transferData.postDataReturn(req, user);

            return new IdTitle(result.path("registratorId").intValue(), result.path("registratorName").textValue());
        } else {
            return null;
        }
    }
}