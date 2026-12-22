package ru.bgcrm.plugin.bgbilling.dao;

import java.util.Collection;

import org.bgerp.app.exception.BGException;
import org.bgerp.model.user.iface.UserAccount;
import org.bgerp.util.xml.XMLUtils;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.TypeFactory;

import ru.bgcrm.model.Page;
import ru.bgcrm.model.user.User;
import ru.bgcrm.plugin.bgbilling.DBInfo;
import ru.bgcrm.plugin.bgbilling.DBInfoManager;
import ru.bgcrm.plugin.bgbilling.Request;
import ru.bgcrm.plugin.bgbilling.TransferData;
import ru.bgcrm.util.Utils;

public class BillingDAO {
    // page
    private static final String RECORD_COUNT = "recordCount";
    private static final String PAGE_INDEX = "pageIndex";
    private static final String PAGE_SIZE = "pageSize";

    protected UserAccount user;
    protected DBInfo dbInfo;

    protected TransferData transferData;

    /** Converter of JSON response to POJO: {@code TypeTreeItem childItem = jsonMapper.convertValue(transferData.postDataReturn(req, user), TypeTreeItem.class);} */
    private ObjectMapper jsonMapper;
    /** Constructor of complex Java types parsed from JSON: {@code jsonTypeFactory.constructCollectionType(List.class, VoiceAccount.class))} */
    private TypeFactory jsonTypeFactory;

    public static String getVersion(User user, String billingId) {
        DBInfo dbInfo = DBInfoManager.getInstance().getDbInfoMap().get(billingId);
        return dbInfo.getVersion();
    }

    public BillingDAO(UserAccount user, String billingId) {
        this.user = user;
        this.dbInfo = DBInfoManager.getInstance().getDbInfoMap().get(billingId);
        if (dbInfo == null) {
            throw new BGException("Не найден биллинг: " + billingId);
        }
        init();
    }

    public BillingDAO(UserAccount user, DBInfo dbInfo) {
        this.user = user;
        this.dbInfo = dbInfo;

        init();
    }

    private void init() {
        transferData = dbInfo.getTransferData();
        jsonMapper = transferData.getObjectMapper();
        jsonTypeFactory = jsonMapper.getTypeFactory();
        transferData.initSession(user);
    }

    public Document doRequest(Request req) {
        return transferData.postData(req, user);
    }

    protected void setPage(Request req, Page page) {
        req.setAttribute(PAGE_INDEX, page.getPageIndex());
        req.setAttribute(PAGE_SIZE, page.getPageSize());
    }

    protected void getPage(Page page, Element data) {
        if (data == null)
            return;
        page.setPageSize(Utils.parseInt(data.getAttribute(PAGE_SIZE)));
        page.setPageIndex(Utils.parseInt(data.getAttribute(PAGE_INDEX)));
        page.setRecordCount(Utils.parseInt(data.getAttribute(RECORD_COUNT)));
    }

    public DBInfo getDbInfo() {
        return dbInfo;
    }

    protected String linesToString(Element node) {
        StringBuilder result = new StringBuilder();
        if (node != null) {
            NodeList nl = node.getElementsByTagName("row");
            final int size = nl.getLength();
            Element row = null;
            for (int i = 0; i < size; i++) {
                row = (Element) nl.item(i);
                String text = XMLUtils.selectText(row, "text()");
                if (Utils.notBlankString(text)) {
                    result.append(text);
                }
                result.append(row.getAttribute("text"));
                result.append("\n");
            }
        }
        return result.toString();
    }

    /**
     * Converts a JSON node to the specified type, wrapping conversion exceptions in {@link BGException}.
     * @param <T> the target type
     * @param value the JSON node
     * @param valueClass the target class
     * @return the converted value
     */
    protected <T> T readJsonValue(JsonNode value, Class<T> valueClass) {
        try {
            return jsonMapper.convertValue(value, valueClass);
        } catch (Exception e) {
            throw new BGException(e);
        }
    }

    /**
     * Parses a JSON string into a node, wrapping parsing exceptions in {@link BGException}.
     * @param value the JSON string
     * @return the parsed JSON node
     */
    protected JsonNode readJsonValue(String value) {
        try {
            return jsonMapper.readTree(value);
        } catch (Exception e) {
            throw new BGException(e);
        }
    }

    /**
     * Converts a JSON node to a collection, wrapping conversion exceptions in {@link BGException}.
     * @param <T> the parsed type
     * @param value the JSON node
     * @param collectionClass the collection class
     * @param elementClass the collection element class
     * @return the parsed value
     */
    protected <T> T readJsonValue(JsonNode value, @SuppressWarnings("rawtypes") Class<? extends Collection> collectionClass, Class<?> elementClass) {
        try {
            JavaType valueType = jsonTypeFactory.constructCollectionType(collectionClass, elementClass);
            return jsonMapper.convertValue(value, valueType);
        } catch (Exception e) {
            throw new BGException(e);
        }
    }
}
